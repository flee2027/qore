package jake2.client.sanji;

import jake2.client.sanji.nodes.node.Parent;

import java.util.List;

public class SanjiRender {
    public static void render(float delta, List<Parent> nodes){
        for (Parent node : nodes){
            node.draw();
        }
    }
}
