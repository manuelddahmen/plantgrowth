/*
 * This file is part of Plants-Growth-2
 *     Plants-Growth-2 is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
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

package one.empty3.growth.graphics.test;

import one.empty3.growth.TestCaseExtended;
import one.empty3.library.Point2D;
import one.empty3.library.Point3D;
import one.empty3.growth.graphics.Turtle2D;
import junit.framework.TestCase;
import org.junit.After;
import org.junit.Before;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Turtle2DTest extends TestCaseExtended {

    @Before
    public void setUp() throws Exception {
        super.setUp();
    }

    @After
    public void tearDown() throws Exception {
    }

    public void testLineRotate() {
        BufferedImage bufferedImage = new BufferedImage(1024, 768, BufferedImage.TYPE_INT_RGB);
        Turtle2D turtle2D = new Turtle2D(bufferedImage);
        Point2D o = new Point2D(turtle2D.getPosition().getX(),
                turtle2D.getPosition().getY());
        assertEqualsPoint3D(turtle2D.getPosition()
                , new Point2D(0.0, 0.).plus(o).get3D());
        turtle2D.line(100.0);
        turtle2D.right(Math.PI / 2);
        assertEqualsPoint3D(turtle2D.getPosition()
                , new Point2D(100.0, 0.).plus(o).get3D());
        turtle2D.line(100.0);
        turtle2D.right(Math.PI / 2);
        assertEqualsPoint3D(turtle2D.getPosition()
                , new Point2D(100.0, -100.).plus(o).get3D());
        turtle2D.line(100.0);
        turtle2D.right(Math.PI / 2);
        assertEqualsPoint3D(turtle2D.getPosition()
                , new Point2D(0.0, -100.).plus(o).get3D());
        turtle2D.line(100.0);
        turtle2D.right(Math.PI / 2);
        assertEqualsPoint3D(turtle2D.getPosition()
                , new Point2D(0.0, 0.0).plus(o).get3D());
        try {
            File dir = new File("testResults");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            ImageIO.write(bufferedImage, "jpg", new File(dir, "testLineRotate.jpg"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void assertEqualsPoint3D(Point3D x, Point3D y) {
        for (int i = 0; i < 3; i++) {
            assertEquals(y.get(i), x.get(i), 0.01);
        }
    }
}
