package jake2.client.sanji;

import jake2.client.ClientGlobals;
import jake2.client.sanji.nodes.Parent;

import java.util.ArrayList;
import java.util.List;

public class Sanji {
    private static List<Parent> nodes;

    public static void init(){
        nodes.clear();
        nodes = new ArrayList<>();
    }

    public static void update(){
        for (Parent node : nodes) {
            node.update(ClientGlobals.cl.time);
        }
    }

    public static List<Parent> getNodes() {
        return nodes;
    }

    public static void append(Parent node){
        nodes.add(node);
    }

    public static void remove(Parent node){
        nodes.remove(node);
    }
}
