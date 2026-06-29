/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.util.obj;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.ArrayList;

/**
 * HellFirePvP@Admin
 * Date: 15.06.2015 / 00:10
 * on WingsExMod
 * GroupObject
 */
public class GroupObject {

    public String name;
    public ArrayList<Face> faces = new ArrayList<>();

    public GroupObject() {
        this("");
    }

    public GroupObject(String name) {
        this.name = name;
    }

    @OnlyIn(Dist.CLIENT)
    public void render(VertexConsumer vb) {
        if (faces.size() > 0) {
            for (Face face : faces) {
                face.addFaceForRender(vb);
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    public void render(VertexConsumer vb, Matrix4f matrix, Matrix3f normalMatrix) {
        if (faces.size() > 0) {
            for (Face face : faces) {
                face.addFaceForRender(vb, matrix, normalMatrix, 0.0004F);
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    public void render(VertexConsumer vb, Matrix4f matrix, Matrix3f normalMatrix, int red, int green, int blue, int alpha) {
        if (faces.size() > 0) {
            for (Face face : faces) {
                face.addFaceForRender(vb, matrix, normalMatrix, 0.0004F, red, green, blue, alpha);
            }
        }
    }
}