package jake2.client.sanji.nodes.image;

import jake2.client.sanji.nodes.node.Node;

import java.util.List;

public class ImageBuilder {
    protected String name;
    protected String type = "image";
    //TODO: Do safe mutable text
    protected String text = "";
    protected int[] pos = new int[2];
    protected List<Node> children;
    protected String src;
    protected int[] size;

    public ImageBuilder name(String name){
        this.name = name;
        return this;
    }

    public ImageBuilder text(String text){
        this.text = text;
        return this;
    }

    public ImageBuilder pos(int[] pos){
        this.pos = pos;
        return this;
    }

    public ImageBuilder children(List<Node> children){
        this.children = children;
        return this;
    }

    public ImageBuilder src(String src){
        this.src = src;
        return this;
    }

    public ImageBuilder size(int[] size){
        this.size = size;
        return this;
    }

    public Image build(){
       return new Image(this);
    }

}
