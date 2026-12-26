package cz.vincik.dracilektvar.client;

import net.minecraft.client.renderer.entity.state.EnderDragonRenderState;

/** What the renderer needs to draw one Fire Dragon (the Ender Dragon's data plus the dragon's size). */
public class FireDragonRenderState extends EnderDragonRenderState {
	public float dragonScale = 1.0F;
	public boolean saddled;
	public boolean hideForRider;
}
