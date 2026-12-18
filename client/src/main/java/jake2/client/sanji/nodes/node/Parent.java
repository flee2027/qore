package jake2.client.sanji.nodes.node;

import jake2.client.sanji.Sanji;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Parent {
    protected final String name;
    protected final String type;
    protected String text;
    protected int[] pos = new int[2]; //x,y не проебись самурай!
    protected List<Node> children;

    public Parent(String name, String type, String text, int[] pos, List<Node> children) {
        Sanji.append(this);
        this.name = name;
        this.type = type == null ? "parent" : type;
        this.text = text;
        this.pos = pos != null ? Arrays.copyOf(pos, 2) : new int[2];
        this.children = new ArrayList<>();
        if (children != null && !children.isEmpty()){
            for (Node child : children) {
                append(child);
            }
        }
    }

    public Parent(ParentBuilder builder){
        Sanji.append(this);
        this.name = builder.name;
        this.type = "parent";
        this.text = builder.text;
        this.pos = builder.pos != null ? Arrays.copyOf(builder.pos, 2) : new int[2];
        this.children = new ArrayList<>();
        if (builder.children != null && !builder.children.isEmpty()){
            for (Node child : builder.children) {
                append(child);
            }
        }
    }

    public void append(Node node){
        if (node.parent == null){
            node.parent = this;
            node.setPos(node.pos);
        }
        children.add(node);
    }

    public void remove(Node node){
        children.remove(node);
        node.clear();
    }

    public void update(float delta) {

    }

    public void draw(){

    }
}
