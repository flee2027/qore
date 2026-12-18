package jake2.client.sanji.nodes.node;

import java.util.List;

public class NodeBuilder {
    protected String name;
    protected String type = "node"; //здесь всегда нода сучка
    protected String text;
    protected int[] pos = new int[2];
    protected List<Node> children;

    public NodeBuilder name(String name){
        this.name = name;
        return this;
    }

    public NodeBuilder text(String text){
        this.text = text;
        return this;
    }

    public NodeBuilder pos(int[] pos){
        this.pos = pos;
        return this;
    }

    public NodeBuilder children(List<Node> children){
        this.children = children;
        return this;
    }

    public Node build(){
       return new Node(this);
    }

}
