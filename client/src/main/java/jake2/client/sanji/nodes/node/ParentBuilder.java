package jake2.client.sanji.nodes.node;

import java.util.List;

public class ParentBuilder {
    protected String name;
    protected String text;
    protected int[] pos = new int[2];
    protected List<Node> children;

    public ParentBuilder name(String name){
        this.name = name;
        return this;
    }

    public ParentBuilder text(String text){
        this.text = text;
        return this;
    }

    public ParentBuilder pos(int[] pos){
        this.pos = pos;
        return this;
    }

    public ParentBuilder children(List<Node> children){
        this.children = children;
        return this;
    }

    public Parent build(){
       return new Parent(this);
    }

}
