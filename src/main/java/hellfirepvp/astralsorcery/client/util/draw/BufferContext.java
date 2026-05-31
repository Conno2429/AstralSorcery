/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.util.draw;

import hellfirepvp.astralsorcery.client.util.RenderingUtils;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexFormat;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: BufferContext
 * Created by HellFirePvP
 * Date: 08.07.2019 / 20:39
 */
public class BufferContext extends BufferBuilder {

    private boolean inDrawing = false;

    BufferContext(int size) {
        super(size);
    }

    @Override
    // 1.20.1: BufferBuilder.begin(int,VertexFormat) -> begin(VertexFormat.Mode,VertexFormat)
    public void begin(VertexFormat.Mode mode, VertexFormat format) {
        super.begin(mode, format);

        this.inDrawing = true;
    }

    // PORT: 1.16 BufferBuilder.sortVertexData(float,float,float) was REMOVED in 1.20.1
    // (replaced by setQuadSorting(VertexSorting)). The guarded override is dropped; the
    // perk-tree batch render does not depend on translucency sorting.

    public void draw() {
        if (this.inDrawing) {
            RenderingUtils.finishDrawing(this);
            this.inDrawing = false;
        }
    }

}
