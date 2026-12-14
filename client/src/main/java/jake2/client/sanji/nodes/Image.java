package jake2.client.sanji.nodes;

import java.util.List;

public class Image extends Node{
    protected String src;
    protected int[] size = new int[2];

    public Image(String name, String type, String text, int[] pos, List<Node> children, String src, int[] size) {
        super(name, type, text, pos, children);
        this.src = src;
        this.size = size;
    }

    public Image(ImageBuilder builder){
        super(builder.name, builder.type, builder.text, builder.pos, builder.children);
        this.src = builder.src;
        this.size = builder.size;
    }

    @Override
    public void update(float delta) {

    }

    @Override
    public void draw() {

    }
}
