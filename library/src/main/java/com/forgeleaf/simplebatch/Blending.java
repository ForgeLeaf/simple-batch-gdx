package com.forgeleaf.simplebatch;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;

public class Blending {
	
	public static final Blending NORMAL = new Blending(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, GL20.GL_ONE, GL20.GL_ONE_MINUS_SRC_ALPHA);
	public static final Blending PREMULTIPLIED_ALPHA = new Blending(GL20.GL_ONE, GL20.GL_ONE_MINUS_SRC_ALPHA, GL20.GL_ONE, GL20.GL_ONE_MINUS_SRC_ALPHA);
	public static final Blending MULTIPLICATIVE = new Blending(GL20.GL_DST_COLOR, GL20.GL_ZERO, GL20.GL_DST_COLOR, GL20.GL_ZERO);
	public static final Blending ADDITIVE = new Blending(GL20.GL_SRC_ALPHA, GL20.GL_ONE, GL20.GL_ONE, GL20.GL_ONE_MINUS_SRC_ALPHA);
	public static final Blending DISABLED = new Blending(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, GL20.GL_ONE, GL20.GL_ONE_MINUS_SRC_ALPHA) {
		
		@Override
		public void apply() {
			Gdx.gl20.glDisable(GL20.GL_BLEND);
		}
		
	};
	
	private int src;
	private int dst;
	private int srcAlpha;
	private int dstAlpha;
	
	protected Blending() {}
	
	public Blending(Blending blending) {
		this(blending.src, blending.dst, blending.srcAlpha, blending.dstAlpha);
	}
	
	public Blending(final int src, final int dst) {
		this.src = src;
		this.dst = dst;
		srcAlpha = src;
		dstAlpha = dst;
	}
	
	public Blending(final int src, final int dst, final int srcAlpha, final int dstAlpha) {
		this.src = src;
		this.dst = dst;
		this.srcAlpha = srcAlpha;
		this.dstAlpha = dstAlpha;
	}
	
	protected Blending reset(int src, int dst, int srcAlpha, int dstAlpha) {
		this.src = src;
		this.dst = dst;
		this.srcAlpha = srcAlpha;
		this.dstAlpha = dstAlpha;
		return this;
	}
	
	public void reset(Blending blending) {
		reset(blending.src, blending.dst, blending.srcAlpha, blending.dstAlpha);
	}
	
	public boolean exact(Blending other) {
		return (src == other.src) && (dst == other.dst) && (srcAlpha == other.srcAlpha) && (dstAlpha == other.dstAlpha);
	}
	
	public int src() {
		return src;
	}
	
	public int dst() {
		return dst;
	}
	
	public int srcAlpha() {
		return srcAlpha;
	}
	
	public int dstAlpha() {
		return dstAlpha;
	}
	
	public void apply() {
		Gdx.gl20.glEnable(GL20.GL_BLEND);
		Gdx.gl20.glBlendFuncSeparate(src, dst, srcAlpha, dstAlpha);
	}
	
}