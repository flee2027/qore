package jake2.client.sanji.nodes.image;

import jake2.client.ClientGlobals;
import jake2.client.sanji.nodes.node.Node;

import java.util.Arrays;
import java.util.List;

public class Image extends Node {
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
        if (size != null && !Arrays.equals(size, new int[]{0,0})){
            ClientGlobals.re.DrawStretchPic(pos[0], pos[1], size[0], size[1], src);
        }
        else{
            ClientGlobals.re.DrawPic(pos[0], pos[1], src);
        }
    }
}
