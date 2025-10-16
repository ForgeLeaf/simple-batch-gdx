package com.forgeleaf.simplebatch;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;

import java.nio.Buffer;

public class SimpleBatchImpl implements SimpleBatch {
	
	private final TextureRegion pixel;
	private final SimpleBatchLocal local;
	
	protected SimpleBatchShim shim;
	
	private final float[] vertices;
	private final Mesh mesh;
	
	private int index;
	private Texture texture;
	
	private float invTexWidth;
	private float invTexHeight;
	
	private boolean drawing;
	
	private final Matrix4 matrix;
	private final Matrix4 transform;
	private final Matrix4 projection;
	private final Matrix4 combined;
	private final Blending blending;
	
	private final ShaderProgram shaderProgram;
	private ShaderProgram customShaderProgram;
	
	private final Color temp;
	private float color;
	
	private int quads;
	private int renderCalls;
	private int totalRenderCalls;
	
	protected SimpleBatchImpl(final int size, final ShaderProgram shader) {
		if (size > 8191)
			throw new IllegalArgumentException("Can't have more than 8191 sprites per batch: " + size);
		
		pixel = SimpleBatch.createPixel(); // To avoid NPEs when drawing...
		local = new SimpleBatchLocal();
		
		final Mesh.VertexDataType vertexDataType = (Gdx.gl30 != null) ? Mesh.VertexDataType.VertexBufferObjectWithVAO : Mesh.VertexDataType.VertexBufferObject;
		mesh = new Mesh(vertexDataType, false, size * 4, size * 6,
				new VertexAttribute(VertexAttributes.Usage.Position, 2, ShaderProgram.POSITION_ATTRIBUTE),
				new VertexAttribute(VertexAttributes.Usage.ColorPacked, 4, ShaderProgram.COLOR_ATTRIBUTE),
				new VertexAttribute(VertexAttributes.Usage.TextureCoordinates, 2, ShaderProgram.TEXCOORD_ATTRIBUTE + "0")
		);
		
		projection = new Matrix4();
		matrix = new Matrix4();
		transform = new Matrix4();
		combined = new Matrix4();
		
		local.update(projection.setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight()));
		vertices = new float[size * SPRITE_SIZE];
		
		int len = size * 6;
		short[] indices = new short[len];
		short j = 0;
		for (int i = 0; i < len; i += 6, j += 4) {
			indices[i] = j;
			indices[i + 1] = (short) (j + 1);
			indices[i + 2] = (short) (j + 2);
			indices[i + 3] = (short) (j + 2);
			indices[i + 4] = (short) (j + 3);
			indices[i + 5] = j;
		}
		mesh.setIndices(indices);
		
		blending = new Blending(Blending.NORMAL);
		shaderProgram = shader;
		
		mesh.bind(shaderProgram);
		mesh.unbind(shaderProgram);
		
		temp = Color.WHITE.cpy();
		color = temp.toFloatBits();
	}
	
	@Override
	public void begin() {
		if (drawing)
			throw new IllegalStateException("end() must be called before begin.");
		quads = 0;
		renderCalls = 0;
		
		Gdx.gl20.glDepthMask(false);
		if (customShaderProgram != null)
			customShaderProgram.bind();
		else
			shaderProgram.bind();
		setupMatrices();
		
		drawing = true;
	}
	
	@Override
	public void end() {
		if (!drawing)
			throw new IllegalStateException("begin() must be called before end.");
		if (index > 0)
			flush();
		texture = null;
		drawing = false;
		
		Gdx.gl20.glDepthMask(true);
		Gdx.gl20.glDisable(GL20.GL_BLEND); /* FIXME: This may be wrong */
	}
	
	@Override
	public Color color() {
		final int intBits = Float.floatToRawIntBits(color);
		temp.r = (intBits & 0xff) / 255f;
		temp.g = ((intBits >>> 8) & 0xff) / 255f;
		temp.b = ((intBits >>> 16) & 0xff) / 255f;
		temp.a = (intBits >>> 25) / 127f;
		return temp;
	}
	
	@Override
	public float packedColor() {
		return color;
	}
	
	@Override
	public void color(final Color color) {
		color(color.toFloatBits());
	}
	
	@Override
	public void color(final float color) {
		this.color = color;
	}
	
	@Override
	public void color(final float r, final float g, final float b, final float a) {
		color(Color.toFloatBits(r, g, b, a));
	}
	
	@Override
	public void validate(final boolean drawing, final boolean pixelRegion) {
		if (drawing && !this.drawing)
			throw new IllegalStateException("begin() must be called before drawing.");
		if (pixelRegion && pixel == null)
			throw new IllegalStateException("Pixel has to be set before drawing shapes.");
	}
	
	@Override
	public void validate(Texture texture) {
		if (texture != this.texture)
			switchTexture(texture);
		else if (index == vertices.length)
			flush();
	}
	
	@Override
	public float invTexWidth() {
		return invTexWidth;
	}
	
	@Override
	public float invTexHeight() {
		return invTexHeight;
	}
	
	@Override
	public TextureRegion pixel() {
		return pixel;
	}
	
	@Override
	public void pixel(final TextureRegion textureRegion) {
		pixel.setRegion(textureRegion);
	}
	
	@Override
	public SimpleBatchLocal local() {
		return local;
	}
	
	@Override
	public int quads() {
		return quads;
	}
	
	@Override
	public int renderCalls() {
		return renderCalls;
	}
	
	@Override
	public int totalRenderCalls() {
		return totalRenderCalls;
	}
	
	@Override
	public void quad(
			final Texture texture,
			final float x1, final float y1, final float c1, final float u1, final float v1,
			final float x2, final float y2, final float c2, final float u2, final float v2,
			final float x3, final float y3, final float c3, final float u3, final float v3,
			final float x4, final float y4, final float c4, final float u4, final float v4
	) {
		
		validate(false, false);
		validate(texture);
		
		vertices[index + X1] = x1;
		vertices[index + Y1] = y1;
		vertices[index + C1] = c1;
		vertices[index + U1] = u1;
		vertices[index + V1] = v1;
		
		vertices[index + X2] = x2;
		vertices[index + Y2] = y2;
		vertices[index + C2] = c2;
		vertices[index + U2] = u2;
		vertices[index + V2] = v2;
		
		vertices[index + X3] = x3;
		vertices[index + Y3] = y3;
		vertices[index + C3] = c3;
		vertices[index + U3] = u3;
		vertices[index + V3] = v3;
		
		vertices[index + X4] = x4;
		vertices[index + Y4] = y4;
		vertices[index + C4] = c4;
		vertices[index + U4] = u4;
		vertices[index + V4] = v4;
		
		index += SPRITE_SIZE;
		quads++;
	}
	
	@Override
	public void draw(final Texture texture, final float[] vertices, int offset, int count) {
		validate(false, false);
		
		int verticesLength = this.vertices.length;
		int remainingVertices = verticesLength;
		if (texture != this.texture)
			switchTexture(texture);
		else {
			remainingVertices -= index;
			if (remainingVertices == 0) {
				flush();
				remainingVertices = verticesLength;
			}
		}
		int copyCount = Math.min(remainingVertices, count);
		
		System.arraycopy(vertices, offset, this.vertices, index, copyCount);
		index += copyCount;
		count -= copyCount;
		while (count > 0) {
			offset += copyCount;
			flush();
			copyCount = Math.min(verticesLength, count);
			System.arraycopy(vertices, offset, this.vertices, 0, copyCount);
			index += copyCount;
			count -= copyCount;
		}
	}
	
	@Override
	public void flush() {
		if (index == 0)
			return;
		
		renderCalls++;
		totalRenderCalls++;
		
		final int count = index / SPRITE_SIZE * 6;
		
		texture.bind();
		
		final Mesh mesh = this.mesh;
		mesh.setVertices(vertices, 0, index);
		
		final Buffer indicesBuffer = mesh.getIndicesBuffer(false);
		indicesBuffer.position(0);
		indicesBuffer.limit(count);
		
		blending.apply();
		
		mesh.render(customShaderProgram != null ? customShaderProgram : shaderProgram, GL20.GL_TRIANGLES, 0, count);
		index = 0;
	}
	
	@Override
	public Blending blending() {
		return blending;
	}
	
	@Override
	public void blending(final Blending blending) {
		if (this.blending.exact(blending))
			return;
		flush();
		this.blending.reset(blending);
	}
	
	@Override
	public Matrix4 projection() {
		return projection;
	}
	
	@Override
	public void projection(final Matrix4 projection) {
		if (drawing)
			flush();
		this.projection.set(projection);
		local.update(projection);
		if (drawing)
			setupMatrices();
	}
	
	@Override
	public void projectionOrthogonal(float x, float y, float width, float height) {
		if (drawing)
			flush();
		projection.setToOrtho2D(x, y, width, height);
		local.update(projection);
		if (drawing)
			setupMatrices();
	}
	
	@Override
	public void projectionScreen() {
		projectionOrthogonal(0f, 0f, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
	}
	
	@Override
	public Matrix4 transform() {
		return transform;
	}
	
	@Override
	public void transform(final Matrix4 transform) {
		if (drawing)
			flush();
		this.transform.set(transform);
		if (drawing)
			setupMatrices();
	}
	
	@Override
	public void transformOrthogonal(float x, float y, float width, float height) {
		if (drawing)
			flush();
		transform.setToOrtho2D(x, y, width, height);
		if (drawing)
			setupMatrices();
	}
	
	@Override
	public void transformReset() {
		transform(matrix);
	}
	
	@Override
	public void shader(final ShaderProgram shader) {
		if (shader == customShaderProgram)
			return;
		if (drawing)
			flush();
		customShaderProgram = shader;
		if (drawing) {
			if (customShaderProgram != null)
				customShaderProgram.bind();
			else
				shaderProgram.bind();
			setupMatrices();
		}
	}
	
	@Override
	public ShaderProgram shader() {
		if (customShaderProgram == null)
			return shaderProgram;
		return customShaderProgram;
	}
	
	@Override
	public boolean drawing() {
		return drawing;
	}
	
	@Override
	public void dispose() {
		mesh.dispose();
	}
	
	protected void setupMatrices() {
		combined.set(projection).mul(transform);
		if (customShaderProgram != null) {
			customShaderProgram.setUniformMatrix("u_projTrans", combined);
			customShaderProgram.setUniformi("u_texture", 0);
		} else {
			shaderProgram.setUniformMatrix("u_projTrans", combined);
			shaderProgram.setUniformi("u_texture", 0);
		}
	}
	
	protected void switchTexture(final Texture texture) {
		flush();
		this.texture = texture;
		invTexWidth = 1f / texture.getWidth();
		invTexHeight = 1f / texture.getHeight();
	}
	
}
