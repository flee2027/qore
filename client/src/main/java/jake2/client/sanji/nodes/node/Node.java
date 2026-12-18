package jake2.client.sanji.nodes.node;

import jake2.client.ClientGlobals;
import jake2.client.Console;
import jake2.client.sanji.Sanji;

import java.util.List;

public class Node extends Parent{
    protected Parent parent;

    public Node(String name, String type, String text,int[] pos, List<Node> children) {
        super(name, type, text, pos, children);
        if (parent != null) {
            setPos(this.pos);
        }
    }

    public Node(NodeBuilder builder){
        super(builder.name, builder.type, builder.text, builder.pos, builder.children);
    }

    public void setPos(int[] newPos){
        for (int i = 0; i < pos.length; i++){
            pos[i] = parent.pos[i] + newPos[i];
        }
    }

    @Override
    public void update(float delta){

    }

    @Override
    public void draw(){
        if (text == null || text.isEmpty()) return;

        int charSize = Console.CHAR_SIZE_PX;
        int x = this.pos[0];
        int y = this.pos[1];

        for (int i = 0; i < this.text.length(); i++){
            char c = this.text.charAt(i);

            int charIndex = c + 128;

            ClientGlobals.re.DrawChar(x + (i * charSize), y, charIndex);
        }

    }

    public void clear() {
        Sanji.remove(this);
    }
}
