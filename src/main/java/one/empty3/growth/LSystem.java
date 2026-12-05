/*
 * This file is part of Plants-Growth-2
 *     Plants-Growth-2 is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 2 of the License, or
 *     (at your option) any later version.
 *
 *     Plants-Growth-2 is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with Plants-Growth-2.  If not, see <http://www.gnu.org/licenses/>.
 */

package one.empty3.growth;

import one.empty3.growth.graphics.Turtle2D;

import java.util.*;
import java.util.function.BiConsumer;

public class LSystem {
    private static final int MAX = 100;
    private int t = 0;
    private HashMap<SymbolSequence, SymbolSequence> rules = new HashMap<>();
    private List<SymbolSequence> symbols = new ArrayList<>();
    private HashSet<Constant> constants = new HashSet<>();
    private Parameters parameters;
    private Map<Symbol, Parameter> initialParameters = new HashMap<>();
    private boolean init = false;

    public LSystem() {
        initFirstSymbols();
    }

    /***
     * Call it just after constructor. // TODO Refactor
     */
    public void init() {
        if (!init)
            parameters = new Parameters(this);
        init = true;
    }

    public void addInitialParameter(Symbol symbol, Parameter parameter) {
        init();
        parameter.lSystem = this;
        initialParameters.put(symbol, parameter);
        parameters.addParameter(0, parameter);
        if (symbol != null && symbol.getValue() != null) {
            String symKey = symbol.getValue().toString();
            if (!symKey.equals(parameter.getName())) {
                Parameter alias = new Parameter(symKey, parameter.getValue());
                alias.lSystem = this;
                parameters.addParameter(0, alias);
            }
        }
    }


    public void addRule(SymbolSequence ss, SymbolSequence action) {
        rules.put(ss.parts(), action);
    }


    public void addInitialParam(Symbol symbol, Parameter parameter) throws Exception {
        addInitialParameter(symbol, parameter);
    }

    public Parameter getInitialParam(Symbol key) {
        return initialParameters.get(key);
    }

    public Parameter getParam(int t, String name) {
        Parameter p = parameters.getParameter(t, name);
        if (p == null) {
            for (Map.Entry<Symbol, Parameter> entry : initialParameters.entrySet()) {
                if (entry.getKey() != null && ("" + entry.getKey().getValue()).equals(name)) {
                    return entry.getValue();
                }
            }
        }
        return p;
    }

    public HashMap<String, Parameter> getParams(int t) {
        return parameters.getParameters(t);
    }

    public HashMap<SymbolSequence, SymbolSequence> getRules() {
        return rules;
    }

    private void initFirstSymbols() {
        t = 0;
        symbols = new ArrayList<>();

    }

    public SymbolSequence applyRules() throws NotWellFormattedSystem {
        /***
         * After this method call, the added sequence will
         * contains the current symbols of the system
         */
        if (getCurrentSymbols() == null) {
            throw new NotWellFormattedSystem("no cuurent symobols");
        }

        SymbolSequence data = getCurrentSymbols().parts();


        SymbolSequence rest = new SymbolSequence();


        for (int i = 0; i < data.size(); i++) {
            boolean matched = false;

            for (java.util.Map.Entry<SymbolSequence, SymbolSequence> entry : rules.entrySet()) {
                int ok = 0;
                SymbolSequence ruleSymbols = entry.getKey().parts();
                SymbolSequence replacement = entry.getValue().parts();
                if (ruleSymbols.size() > 0 && i + ruleSymbols.size() <= data.size()) {
                    for (int j = 0; j < ruleSymbols.size(); j++) {
                        if (data.get(i + j).equals(ruleSymbols.get(j))) {
                            ok++;
                        } else {
                            break;
                        }
                    }
                    if (ok == ruleSymbols.size()) {
                        rest.addAll(replacement);
                        i = i + ruleSymbols.size() - 1;
                        matched = true;
                        break;
                    }
                }
            }
            if (!matched) {
                rest.add(data.get(i));
            }

        }
        t++;
        updateParams();

        symbols.add(rest);

        //System.out.println(this);


        return rest;
    }

    public void addRule(String search, String replacement) {
        SymbolSequence[] rule = new SymbolSequence[2];
        rule[0] = new SymbolSequence();
        rule[1] = new SymbolSequence();

        for (int idx = 0; idx < search.length(); idx++) {
            rule[0].add(new Symbol(search.charAt(idx)));
        }

        for (int idx = 0; idx < replacement.length(); idx++) {
            rule[1].add(new Symbol(replacement.charAt(idx)));
        }

        addRule(rule[0], rule[1]);
    }

    public void addInitialSymbols(String is) {
        SymbolSequence start = new SymbolSequence();
        for (int idx = 0; idx < is.length(); idx++) {
            start.add(new Symbol(is.charAt(idx)));
        }
        setCurrentSymbols(start);
    }

    private void updateParams() {
        HashMap<String, Parameter> prevParams = this.parameters.getParameters(t - 1);
        if (prevParams != null) {
            prevParams.forEach(new BiConsumer<String, Parameter>() {
                @Override
                public void accept(String s, Parameter parameter) {
                    if (parameter != null) {
                        Parameter nextParam;
                        if (parameter instanceof FunctionalParameter && parameter.getFormula() != null) {
                            FunctionalParameter fp = new FunctionalParameter(
                                    parameter.getName(),
                                    parameter.getValue(),
                                    parameter.getFormula());
                            fp.lSystem = LSystem.this;
                            Double val = fp.eval(getT(), 1);
                            fp.setValue(val);
                            nextParam = fp;
                        } else {
                            nextParam = new Parameter(parameter.getName(), parameter.getValue());
                            nextParam.lSystem = LSystem.this;
                        }
                        LSystem.this.addParameter(t, nextParam);
                    }
                }
            });
        }
    }


    public void sequenceGraphics(Turtle2D turtle2D) {

    }

    public SymbolSequence getCurrentSymbols() {

        if (symbols.isEmpty()) {
            SymbolSequence ss;
            symbols.add(ss = new SymbolSequence());
            initialParameters.forEach((symbol, parameter) -> {
                if (!ss.getSymbols().contains(symbol)) {
                    ss.add(symbol);
                }
            });
            return symbols.get(0);
        }
        if (symbols.size() <= t)
            return symbols.get(symbols.size() - 1);
        return symbols.get(t);
    }

    public void setCurrentSymbols(SymbolSequence ss) {
        if (symbols.size() == 1 && symbols.get(0).size() == 0 && t == 0) {
            symbols.set(0, ss);
        } else {
            symbols.add(ss);
        }
    }

    public String toString() {
        StringBuilder sb = new StringBuilder("LSystem(t==").append(t).append("\n");
        for (int idx = 0; idx < symbols.size(); idx++) {
            sb.append("\nData\nSTEP").append(idx).append("\n----\n");
            sb.append(symbols.get(idx).parts().toString());
        }
        sb.append("\nParameters values: \n");
        sb.append(parameters != null ? parameters.toString() : "null");
        sb.append("\nInitial parameters: \n");
        initialParameters.forEach((symbol, parameter) ->
                sb.append("Symbol : ").append(symbol.getValue()).append(" Parameter : ").append(parameter.toString()).append("\n")
        );
        sb.append("\nRules:\n");
        rules.forEach((symbolSequence, action) ->
                sb.append("RULE\n").append(symbolSequence.toString()).append("\t==>>> ").append(action.toString()).append("\n")
        );
        return sb.toString();
    }

    public Map<Symbol, Parameter> getInitialParameters() {
        HashMap<String, Double> params = new HashMap<String, Double>();
        initialParameters.forEach(new BiConsumer<Symbol, Parameter>() {
            @Override
            public void accept(Symbol symbol, Parameter parameter) {
                params.put(symbol.getValue().toString(), parameter.getValue());
            }
        });
        return initialParameters;
    }

    int i = 0;

    public int getT() {
        return t;
    }

    public void addParameter(int t, Parameter functionalParameter) {
        init();
        functionalParameter.lSystem = this;
        if (t == 0) {
            addInitialParam(functionalParameter);
        }

        parameters.addParameter(t, functionalParameter);

    }

    public void addInitialParam(Parameter f) {
        init();
        f.lSystem = this;
        parameters.addParameter(0, f);
    }

    public void setCurrentSymbols(String a) {
        SymbolSequence start = new SymbolSequence();
        for (int idx = 0; idx < a.length(); idx++) {
            start.add(new Symbol(a.charAt(idx)));
        }
        setCurrentSymbols(start);
    }
}
