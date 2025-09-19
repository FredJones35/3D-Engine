import java.awt.*;
import java.util.ArrayList;

public class Tetrahedron {
    ArrayList<Triangle> triangles = new ArrayList<>();

    public Tetrahedron(Triangle t1, Triangle t2, Triangle t3, Triangle t4) {
        triangles.add(t1);
        triangles.add(t2);
        triangles.add(t3);
        triangles.add(t4);
    }
}
