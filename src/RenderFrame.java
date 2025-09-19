import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.image.BufferedImage;

public class RenderFrame {
    public static void main(String[] args) {
        JFrame frame = new JFrame();
        Container pane = frame.getContentPane();
        pane.setLayout(new BorderLayout());

        JSlider lr_slider = new JSlider(0, 360, 180);
        pane.add(lr_slider, BorderLayout.SOUTH);


        JSlider ud_slider = new JSlider(SwingConstants.VERTICAL, -90, 90, 0);
        pane.add(ud_slider, BorderLayout.EAST);

        JPanel renderPanel = new JPanel() {
            public void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(Color.BLACK);
                g2.fillRect(0, 0, getWidth(), getHeight());

                Tetrahedron tetrahedron = new Tetrahedron(new Triangle(new Vertex(100, 100, 100),
                        new Vertex(-100, -100, 100),
                        new Vertex(-100, 100, -100),
                        Color.WHITE),
                        new Triangle(new Vertex(100, 100, 100),
                                new Vertex(-100, -100, 100),
                                new Vertex(100, -100, -100),
                                Color.RED),
                        new Triangle(new Vertex(-100, 100, -100),
                                new Vertex(100, -100, -100),
                                new Vertex(100, 100, 100),
                                Color.GREEN),
                        new Triangle(new Vertex(-100, 100, -100),
                                new Vertex(100, -100, -100),
                                new Vertex(-100, -100, 100),
                                Color.BLUE));

                double xz_rotation = Math.toRadians(lr_slider.getValue());
                Matrix3x3 xz_transformation_matrix = new Matrix3x3(
                        new double[] {
                                Math.cos(xz_rotation),0,-Math.sin(xz_rotation),
                                0,1,0,
                                Math.sin(xz_rotation),0,Math.cos(xz_rotation)
                        }
                );

                double yz_rotation = Math.toRadians(ud_slider.getValue());
                Matrix3x3 yz_transformation_matrix = new Matrix3x3(new double[] {
                        1, 0, 0,
                        0, Math.cos(yz_rotation), Math.sin(yz_rotation),
                        0, -Math.sin(yz_rotation), Math.cos(yz_rotation)
                });

                Matrix3x3 general_transformation = xz_transformation_matrix.multiply(yz_transformation_matrix);

                BufferedImage img = new BufferedImage(getWidth(),getHeight(),BufferedImage.TYPE_INT_ARGB);
                double[] imgDepth = new double[img.getWidth()*img.getHeight()];
                for (int i = 0; i < imgDepth.length; i++) {
                    imgDepth[i] = Double.NEGATIVE_INFINITY;
                }
                for (int i = 0; i < tetrahedron.triangles.size(); i++) {
                    Triangle current_triangle = tetrahedron.triangles.get(i);
                    Vertex v1 = general_transformation.transform(current_triangle.v1);
                    Vertex v2 = general_transformation.transform(current_triangle.v2);
                    Vertex v3 = general_transformation.transform(current_triangle.v3);

                    v1.x += getWidth() / 2;
                    v1.y += getHeight() / 2;
                    v2.x += getWidth() / 2;
                    v2.y += getHeight() / 2;
                    v3.x += getWidth() / 2;
                    v3.y += getHeight() / 2;

                    // compute rectangular bounds for triangle
                    int minX = (int) Math.max(0, Math.ceil(Math.min(v1.x, Math.min(v2.x, v3.x))));
                    int maxX = (int) Math.min(img.getWidth() - 1,
                            Math.floor(Math.max(v1.x, Math.max(v2.x, v3.x))));
                    int minY = (int) Math.max(0, Math.ceil(Math.min(v1.y, Math.min(v2.y, v3.y))));
                    int maxY = (int) Math.min(img.getHeight() - 1,
                            Math.floor(Math.max(v1.y, Math.max(v2.y, v3.y))));

                    double triangleArea =
                            (v1.y - v3.y) * (v2.x - v3.x) + (v2.y - v3.y) * (v3.x - v1.x);// üçgenin iz düşümü alanını hesaplar

                    for (int y = minY; y <= maxY; y++) {
                        for (int x = minX; x <= maxX; x++) {
                            double b1 =
                                    ((y - v3.y) * (v2.x - v3.x) + (v2.y - v3.y) * (v3.x - x)) / triangleArea;
                            double b2 =
                                    ((y - v1.y) * (v3.x - v1.x) + (v3.y - v1.y) * (v1.x - x)) / triangleArea;
                            double b3 =
                                    ((y - v2.y) * (v1.x - v2.x) + (v1.y - v2.y) * (v2.x - x)) / triangleArea;
                            if (b1 >= 0 && b1 <= 1 && b2 >= 0 && b2 <= 1 && b3 >= 0 && b3 <= 1) {
                                double depth = b1 * v1.z + b2 * v2.z + b3 * v3.z;
                                int zIndex = y * img.getWidth() + x;
                                if (imgDepth[zIndex] < depth) {
                                    img.setRGB(x, y, current_triangle.color.getRGB());
                                    imgDepth[zIndex] = depth;
                                }
                            }

                        }
                    }

                }

                g2.drawImage(img, 0, 0, null);
            }
        };
        lr_slider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                renderPanel.repaint();
            }
        });

        ud_slider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                renderPanel.repaint();
            }
        });

        pane.add(renderPanel, BorderLayout.CENTER);

        frame.setSize(400, 400);
        frame.setVisible(true);


    }
}
