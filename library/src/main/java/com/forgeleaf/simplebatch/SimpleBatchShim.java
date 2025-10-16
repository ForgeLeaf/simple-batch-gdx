package com.forgeleaf.simplebatch;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Affine2;
import com.badlogic.gdx.math.Matrix4;

public final class SimpleBatchShim implements Batch {
	
	private final SimpleBatch batch;
	private final Blending blending;
	
	SimpleBatchShim(SimpleBatch batch) {
		this.batch = batch;
		blending = new Blending();
	}
	
	@Override
	public void begin() {
		batch.begin();
	}
	
	@Override
	public void end() {
		batch.end();
	}
	
	@Override
	public void setColor(Color tint) {
		batch.color(tint);
	}
	
	@Override
	public void setColor(float r, float g, float b, float a) {
		batch.color(r, g, b, a);
	}
	
	@Override
	public Color getColor() {
		return batch.color();
	}
	
	@Override
	public void setPackedColor(float packedColor) {
		batch.color(packedColor);
	}
	
	@Override
	public float getPackedColor() {
		return batch.packedColor();
	}
	
	@Override
	public void draw(Texture texture, float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float rotation, int srcX, int srcY, int srcWidth, int srcHeight, boolean flipX, boolean flipY) {
		batch.draw(texture, x, y, originX, originY, width, height, scaleX, scaleY, rotation, srcX, srcY, srcWidth, srcHeight, flipX, flipY);
	}
	
	@Override
	public void draw(Texture texture, float x, float y, float width, float height, int srcX, int srcY, int srcWidth, int srcHeight, boolean flipX, boolean flipY) {
		batch.draw(texture, x, y, width, height, srcX, srcY, srcWidth, srcHeight, flipX, flipY);
	}
	
	@Override
	public void draw(Texture texture, float x, float y, int srcX, int srcY, int srcWidth, int srcHeight) {
		batch.draw(texture, x, y, srcX, srcY, srcWidth, srcHeight);
	}
	
	@Override
	public void draw(Texture texture, float x, float y, float width, float height, float u, float v, float u2, float v2) {
		batch.draw(texture, x, y, width, height, u, v, u2, v2);
	}
	
	@Override
	public void draw(Texture texture, float x, float y) {
		batch.draw(texture, x, y);
	}
	
	@Override
	public void draw(Texture texture, float x, float y, float width, float height) {
		batch.draw(texture, x, y, width, height);
	}
	
	@Override
	public void draw(Texture texture, float[] spriteVertices, int offset, int count) {
		batch.draw(texture, spriteVertices, offset, count);
	}
	
	@Override
	public void draw(TextureRegion region, float x, float y) {
		batch.draw(region, x, y);
	}
	
	@Override
	public void draw(TextureRegion region, float x, float y, float width, float height) {
		batch.draw(region, x, y, width, height);
	}
	
	@Override
	public void draw(TextureRegion region, float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float rotation) {
		batch.draw(region, x, y, originX, originY, width, height, scaleX, scaleY, rotation);
	}
	
	@Override
	public void draw(TextureRegion region, float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float rotation, boolean clockwise) {
		batch.draw(region, x, y, originX, originY, width, height, scaleX, scaleY, rotation, clockwise);
	}
	
	@Override
	public void draw(TextureRegion region, float width, float height, Affine2 transform) {
		batch.draw(region, width, height, transform);
	}
	
	@Override
	public void flush() {
		batch.flush();
	}
	
	@Override
	public void disableBlending() {
		batch.blending(Blending.DISABLED);
	}
	
	@Override
	public void enableBlending() {
		batch.blending(Blending.NORMAL);
	}
	
	@Override
	public void setBlendFunction(int srcFunc, int dstFunc) {
		batch.blending(blending.reset(srcFunc, dstFunc, srcFunc, dstFunc));
	}
	
	@Override
	public void setBlendFunctionSeparate(int srcFuncColor, int dstFuncColor, int srcFuncAlpha, int dstFuncAlpha) {
		batch.blending(blending.reset(srcFuncColor, dstFuncColor, srcFuncAlpha, dstFuncAlpha));
	}
	
	@Override
	public int getBlendSrcFunc() {
		return batch.blending().src();
	}
	
	@Override
	public int getBlendDstFunc() {
		return batch.blending().dst();
	}
	
	@Override
	public int getBlendSrcFuncAlpha() {
		return batch.blending().srcAlpha();
	}
	
	@Override
	public int getBlendDstFuncAlpha() {
		return batch.blending().dstAlpha();
	}
	
	@Override
	public Matrix4 getProjectionMatrix() {
		return batch.projection();
	}
	
	@Override
	public Matrix4 getTransformMatrix() {
		return batch.transform();
	}
	
	@Override
	public void setProjectionMatrix(Matrix4 projection) {
		batch.projection(projection);
	}
	
	@Override
	public void setTransformMatrix(Matrix4 transform) {
		batch.transform(transform);
	}
	
	@Override
	public void setShader(ShaderProgram shader) {
		batch.shader(shader);
	}
	
	@Override
	public ShaderProgram getShader() {
		return batch.shader();
	}
	
	@Override
	public boolean isBlendingEnabled() {
		return batch.blending() != Blending.DISABLED;
	}
	
	@Override
	public boolean isDrawing() {
		return batch.drawing();
	}
	
	@Override
	public void dispose() {
		batch.dispose();
	}
	
}
