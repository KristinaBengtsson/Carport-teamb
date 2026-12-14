package entities.materials;

public class Post extends Material {

    public Post(int postId, String type, double price, int length, int width, int height) {
        super(postId, type, price, length, width, height);
    }

    public Post(int materialId, String type, String description, double price, int length, int width, int height) {
        super(materialId, type, description, price, length, width, height);
    }
}
