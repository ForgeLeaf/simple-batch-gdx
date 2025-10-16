package com.forgeleaf.simplebatch;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.utils.GdxRuntimeException;

public interface SimpleBatch {

	static SimpleBatch create() {
		return create(1024);
	}

	static SimpleBatch create(int size) {
		return new SimpleBatchImpl(size, createDefaultShader());
	}

	static SimpleBatch create(int size, ShaderProgram shader) {
		return new SimpleBatchImpl(size, shader);
	}

	static Batch shim(SimpleBatch batch) {
		if (!(batch instanceof SimpleBatchImpl quadBatch))
			throw new GdxRuntimeException("Batch is not a QuadBatchImpl");
		SimpleBatchShim shim = quadBatch.shim;
		if (shim == null)
			shim = quadBatch.shim = new SimpleBatchShim(batch);
		return shim;
	}

	static TextureRegion createPixel() {
		final Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
		pixmap.drawPixel(0, 0, Color.rgba8888(Color.WHITE));
		final Texture texture = new Texture(pixmap);
		pixmap.dispose();
		return new TextureRegion(texture);
	}

	static ShaderProgram createDefaultShader() {
		final ShaderProgram shader = new ShaderProgram("""
				attribute vec4 a_position;
				attribute vec4 a_color;
				attribute vec2 a_texCoord0;
				
				uniform mat4 u_projTrans;
				
				varying vec4 v_color;
				varying vec2 v_texCoords;
				
				void main() {
					v_color = a_color;
					v_color.a = v_color.a * (255.0 / 254.0);
					v_texCoords = a_texCoord0;
					gl_Position = u_projTrans * a_position;
				}
				""", """
					#ifdef GL_ES
						#define LOWP lowp
						precision mediump float;
					#else
						#define LOWP\s
					#endif
				
					varying LOWP vec4 v_color;
					varying vec2 v_texCoords;
				
					uniform sampler2D u_texture;
				
					void main() {
						gl_FragColor = v_color * texture2D(u_texture, v_texCoords);
					}
				\t""");
		if (!shader.isCompiled())
			throw new GdxRuntimeException("Unable to compile default shader: " + shader.getLog());
		return shader;
	}

	/* VERTEX BEGIN */
	int X1 = 0, Y1 = 1, C1 = 2, U1 = 3, V1 = 4;
	int X2 = 5, Y2 = 6, C2 = 7, U2 = 8, V2 = 9;
	int X3 = 10, Y3 = 11, C3 = 12, U3 = 13, V3 = 14;
	int X4 = 15, Y4 = 16, C4 = 17, U4 = 18, V4 = 19;
	/* VERTEX END */

	int VERTEX_SIZE = (2 + 1 + 2);
	int SPRITE_SIZE = 4 * VERTEX_SIZE;

	void begin();

	void end();

	Color color();

	float packedColor();

	void color(Color color);

	void color(float color);

	void color(float r, float g, float b, float a);

	void validate(boolean drawing, boolean pixelRegion);

	void validate(Texture texture);

	float invTexWidth();

	float invTexHeight();

	TextureRegion pixel();

	void pixel(TextureRegion textureRegion);

	SimpleBatchLocal local();

	int quads();

	int renderCalls();

	int totalRenderCalls();

	default void point(Vector2 position, float radius, Color color) {
		point(position.x, position.y, radius, color);
	}

	default void point(float x, float y, float radius, Color color) {
		SimpleBatchLocal local = local();
		radius *= local.spaceFactor;
		fill(x - radius, y - radius, radius, radius, color);
	}

	default void rectangle(Rectangle rectangle, float stroke, Color color) {
		rectangle(rectangle.x, rectangle.y, rectangle.width, rectangle.height, stroke, color);
	}

	default void rectangle(float x, float y, float width, float height, float stroke, Color color) {
		validate(false, true);
		final float colorBits = color.toFloatBits();
		line(x, y, colorBits, x + width, y, colorBits, stroke);
		line(x + width, y, colorBits, x + width, y + height, colorBits, stroke);
		line(x + width, y + height, colorBits, x, y + height, colorBits, stroke);
		line(x, y + height, colorBits, x, y, colorBits, stroke);
	}

	default void rectangle(float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float degrees, float stroke, Color color) {
		validate(false, true);
		final float colorBits = color.toFloatBits();
		float cos = MathUtils.cosDeg(degrees);
		float sin = MathUtils.sinDeg(degrees);
		float fx = -originX;
		float fy = -originY;
		float fx2 = width - originX;
		float fy2 = height - originY;
		if (scaleX != 1 || scaleY != 1) {
			fx *= scaleX;
			fy *= scaleY;
			fx2 *= scaleX;
			fy2 *= scaleY;
		}
		float worldOriginX = x + originX;
		float worldOriginY = y + originY;
		float x1 = cos * fx - sin * fy + worldOriginX;
		float y1 = sin * fx + cos * fy + worldOriginY;
		float x2 = cos * fx2 - sin * fy + worldOriginX;
		float y2 = sin * fx2 + cos * fy + worldOriginY;
		float x3 = cos * fx2 - sin * fy2 + worldOriginX;
		float y3 = sin * fx2 + cos * fy2 + worldOriginY;
		float x4 = x1 + (x3 - x2);
		float y4 = y3 - (y2 - y1);
		line(x1, y1, colorBits, x2, y2, colorBits, stroke);
		line(x2, y2, colorBits, x3, y3, colorBits, stroke);
		line(x3, y3, colorBits, x4, y4, colorBits, stroke);
		line(x4, y4, colorBits, x1, y1, colorBits, stroke);
	}

	default void dashRectangle(Rectangle rectangle, float stroke, int minDivisions, float offset, Color color) {
		dashRectangle(rectangle.x, rectangle.y, rectangle.width, rectangle.height, stroke, minDivisions, offset, color);
	}

	default void dashRectangle(float x, float y, float width, float height, float stroke, int minDivisions, float offset, Color color) {
		validate(false, true);
		if (width == 0f || height == 0f)
			return; // Prevents a crash!
		final float colorBits = color.toFloatBits();
		float aspectRatio = width / height;
		int horizontalDivisions = (int) Math.max(minDivisions, minDivisions * aspectRatio);
		int verticalDivisions = (int) Math.max(minDivisions, minDivisions / aspectRatio);
		horizontalDivisions += horizontalDivisions % 2;
		verticalDivisions += verticalDivisions % 2;
		float normalizedOffset = (offset % 1f) * 2f * (width + height) / minDivisions;
		dashLine(x, y, colorBits, x + width, y, colorBits, stroke, horizontalDivisions, normalizedOffset);
		dashLine(x + width, y, colorBits, x + width, y + height, colorBits, stroke, verticalDivisions, normalizedOffset);
		dashLine(x + width, y + height, colorBits, x, y + height, colorBits, stroke, horizontalDivisions, normalizedOffset);
		dashLine(x, y + height, colorBits, x, y, colorBits, stroke, verticalDivisions, normalizedOffset);
	}

	default void dashRectangle(float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float degrees, float stroke, int minDivisions, float offset, Color color) {
		validate(false, true);
		final float colorBits = color.toFloatBits();
		if (width == 0f || height == 0f)
			return; // Prevents a crash!
		float cos = MathUtils.cosDeg(degrees);
		float sin = MathUtils.sinDeg(degrees);
		float fx = -originX;
		float fy = -originY;
		float fx2 = width - originX;
		float fy2 = height - originY;
		if (scaleX != 1 || scaleY != 1) {
			fx *= scaleX;
			fy *= scaleY;
			fx2 *= scaleX;
			fy2 *= scaleY;
		}
		float worldOriginX = x + originX;
		float worldOriginY = y + originY;
		float x1 = cos * fx - sin * fy + worldOriginX;
		float y1 = sin * fx + cos * fy + worldOriginY;
		float x2 = cos * fx2 - sin * fy + worldOriginX;
		float y2 = sin * fx2 + cos * fy + worldOriginY;
		float x3 = cos * fx2 - sin * fy2 + worldOriginX;
		float y3 = sin * fx2 + cos * fy2 + worldOriginY;
		float x4 = x1 + (x3 - x2);
		float y4 = y3 - (y2 - y1);
		float aspectRatio = width / height;
		int horizontalDivisions = (int) Math.max(minDivisions, minDivisions * aspectRatio);
		int verticalDivisions = (int) Math.max(minDivisions, minDivisions / aspectRatio);
		horizontalDivisions += horizontalDivisions % 2;
		verticalDivisions += verticalDivisions % 2;
		float normalizedOffset = (offset % 1f) * 2f * (width + height) / minDivisions;
		dashLine(x1, y1, colorBits, x2, y2, colorBits, stroke, horizontalDivisions, normalizedOffset);
		dashLine(x2, y2, colorBits, x3, y3, colorBits, stroke, verticalDivisions, normalizedOffset);
		dashLine(x3, y3, colorBits, x4, y4, colorBits, stroke, horizontalDivisions, normalizedOffset);
		dashLine(x4, y4, colorBits, x1, y1, colorBits, stroke, verticalDivisions, normalizedOffset);
	}

	default void lineAngle(float x, float y, float angle, float length, float stroke, Color color) {
		final Vector2 vector = local().rotate(length, angle);
		line(x, y, x + vector.x, y + vector.y, stroke, color);
	}

	default void lineAngleCenter(float x, float y, float angle, float length, float stroke, Color color) {
		final Vector2 vector = local().rotate(length, angle);
		line(x - vector.x / 2, y - vector.y / 2, x + vector.x / 2, y + vector.y / 2, stroke, color);
	}

	default void line(float x, float y, float x2, float y2, float stroke, Color color) {
		line(x, y, color.toFloatBits(), x2, y2, color.toFloatBits(), stroke);
	}

	default void line(float x, float y, Color c, float x2, float y2, Color c2, float stroke) {
		line(x, y, c.toFloatBits(), x2, y2, c2.toFloatBits(), stroke);
	}

	default void line(float x, float y, float c, float x2, float y2, float c2, float stroke) {
		validate(false, true);
		final float halfStroke = (local().spaceFactor * stroke) / 2f;
		final float len = Vector2.len(x2 - x, y2 - y);
		final float differenceX = (x2 - x) / len * halfStroke;
		final float differenceY = (y2 - y) / len * halfStroke;
		final TextureRegion pixel = pixel();
		final float u = pixel.getU();
		final float v = pixel.getV();
		quad(
				pixel.getTexture(),
				x - differenceX - differenceY, y - differenceY + differenceX, c, u, v,
				x - differenceX + differenceY, y - differenceY - differenceX, c, u, v,
				x2 + differenceX + differenceY, y2 + differenceY - differenceX, c2, u, v,
				x2 + differenceX - differenceY, y2 + differenceY + differenceX, c2, u, v
		);
	}

	default void dashLine(float x, float y, Color c, float x2, float y2, Color c2, float stroke, int divisions) {
		dashLine(x, y, c.toFloatBits(), x2, y2, c2.toFloatBits(), stroke, divisions);
	}

	default void dashLine(float x, float y, float c, float x2, float y2, float c2, float stroke, int divisions) {
		validate(false, true);
		float dx = x2 - x;
		float dy = y2 - y;
		for (int i = 0; i < divisions; i += 2) {
			line(
					x + ((float) i / divisions) * dx, y + ((float) i / divisions) * dy, c,
					x + ((i + 1f) / divisions) * dx, y + ((i + 1f) / divisions) * dy, c2,
					stroke
			);
		}
	}

	default void dashLine(float x, float y, Color c, float x2, float y2, Color c2, float stroke, int divisions, float offset) {
		dashLine(x, y, c.toFloatBits(), x2, y2, c2.toFloatBits(), stroke, divisions, offset);
	}

	default void dashLine(float x, float y, float c, float x2, float y2, float c2, float stroke, int divisions, float offset) {
		validate(false, true);
		float dx = x2 - x;
		float dy = y2 - y;
		offset = (offset % 1f) / divisions;
		for (int i = 0; i < divisions; i += 2) {
			float start = ((float) i / divisions) + offset;
			float end = ((i + 1f) / divisions) + offset;
			if (start > 1 || end > 1) {
				if (start < 1) {
					line(
							x + start * dx, y + start * dy, c,
							x + dx, y + dy, c2,
							stroke
					);
				}
				if (end > 1) {
					line(
							x, y, c,
							x + (end - 1) * dx, y + (end - 1) * dy, c2,
							stroke
					);
				}
			} else {
				line(
						x + start * dx, y + start * dy, c,
						x + end * dx, y + end * dy, c2,
						stroke
				);
			}
		}
	}

	default void fill(Rectangle rectangle, Color color) {
		fill(rectangle.x, rectangle.y, rectangle.width, rectangle.height, color);
	}

	default void fill(float x, float y, float width, float height, Color color) {
		validate(false, true);
		final TextureRegion pixel = pixel();
		final float u = pixel.getU();
		final float v = pixel.getV();
		final float c = color.toFloatBits();
		quad(pixel.getTexture(),
				x, y, c, u, v,
				x + width, y, c, u, v,
				x + width, y + height, c, u, v,
				x, y + height, c, u, v
		);
	}

	default void circle(Circle circle, float stroke, Color color) {
		circle(circle.x, circle.y, circle.radius, stroke, color);
	}

	default void circle(float x, float y, float radius, float stroke, Color color) {
		validate(false, true);
		final int sides = 11 + (int) ((radius / local().spaceFactor) * 0.4f);
		final float space = 360f / sides;
		final float halfStep = (local().spaceFactor * stroke) / 2f / MathUtils.cosDeg(space / 2f);
		final float rLeft = radius - halfStep;
		final float rRight = radius + halfStep;
		final TextureRegion pixel = pixel();
		final float colorBits = color.toFloatBits();
		final float u = pixel.getU();
		final float v = pixel.getV();
		for (int i = 0; i < sides; i++) {
			final float a = space * i;
			final float cos = MathUtils.cosDeg(a);
			final float sin = MathUtils.sinDeg(a);
			final float cos2 = MathUtils.cosDeg(a + space);
			final float sin2 = MathUtils.sinDeg(a + space);
			quad(pixel.getTexture(),
					x + rLeft * cos, y + rLeft * sin, colorBits, u, v,
					x + rLeft * cos2, y + rLeft * sin2, colorBits, u, v,
					x + rRight * cos2, y + rRight * sin2, colorBits, u, v,
					x + rRight * cos, y + rRight * sin, colorBits, u, v
			);
		}
	}

	default void dashCircle(Circle circle, float stroke, float offset, Color color) {
		dashCircle(circle.x, circle.y, circle.radius, offset, stroke, color);
	}

	default void dashCircle(float x, float y, float radius, float stroke, float offset, Color color) {
		validate(false, true);
		int sides = 10 + (int) ((radius / local().spaceFactor) * 0.6f);
		if (sides % 2 == 1)
			sides++;
		final Vector2 vector = local().zero();
		final float colorBits = color.toFloatBits();
		final float angleStep = 360f / sides;
		float normalizedOffset = (offset % 1f) * 360f;
		for (int i = 0; i < sides; i += 2) {
			vector.set(radius, 0).rotateDeg(angleStep * i + 90 + normalizedOffset);
			float x1 = vector.x;
			float y1 = vector.y;
			vector.set(radius, 0).rotateDeg(angleStep * (i + 1) + 90 + normalizedOffset);
			line(x1 + x, y1 + y, colorBits, vector.x + x, vector.y + y, colorBits, stroke);
		}
	}

	default void spikes(float x, float y, float radius, float length, int spikes, float stroke, Color color, float rotation) {
		Vector2 vector = local().zero();
		float step = 360f / spikes;
		for (int i = 0; i < spikes; i++) {
			vector.set(radius, 0f).rotateDeg(i * step + rotation);
			float x1 = vector.x;
			float y1 = vector.y;
			vector.setLength(radius + length);
			line(x + x1, y + y1, x + vector.x, y + vector.y, stroke, color);
		}
	}

	default void spikes(float x, float y, float radius, float length, int spikes, float stroke, Color color) {
		spikes(x, y, radius, length, spikes, stroke, color, 0f);
	}

	void quad(
			Texture texture,
			float x1, float y1, float c1, float u1, float v1,
			float x2, float y2, float c2, float u2, float v2,
			float x3, float y3, float c3, float u3, float v3,
			float x4, float y4, float c4, float u4, float v4
	);

	default void draw(Texture texture, float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float rotation, int srcX, int srcY, int srcWidth, int srcHeight, boolean flipX, boolean flipY) {
		validate(false, false);
		validate(texture);

		final float worldOriginX = x + originX;
		final float worldOriginY = y + originY;
		float fx = -originX;
		float fy = -originY;
		float fx2 = width - originX;
		float fy2 = height - originY;

		if (scaleX != 1 || scaleY != 1) {
			fx *= scaleX;
			fy *= scaleY;
			fx2 *= scaleX;
			fy2 *= scaleY;
		}

		final float p1x = fx;
		final float p1y = fy;
		final float p2x = fx;
		final float p2y = fy2;
		final float p3x = fx2;
		final float p3y = fy2;
		final float p4x = fx2;
		final float p4y = fy;

		float x1;
		float y1;
		float x2;
		float y2;
		float x3;
		float y3;
		float x4;
		float y4;

		if (rotation != 0) {
			final float cos = MathUtils.cosDeg(rotation);
			final float sin = MathUtils.sinDeg(rotation);

			x1 = cos * p1x - sin * p1y;
			y1 = sin * p1x + cos * p1y;

			x2 = cos * p2x - sin * p2y;
			y2 = sin * p2x + cos * p2y;

			x3 = cos * p3x - sin * p3y;
			y3 = sin * p3x + cos * p3y;

			x4 = x1 + (x3 - x2);
			y4 = y3 - (y2 - y1);
		} else {
			x1 = p1x;
			y1 = p1y;

			x2 = p2x;
			y2 = p2y;

			x3 = p3x;
			y3 = p3y;

			x4 = p4x;
			y4 = p4y;
		}

		x1 += worldOriginX;
		y1 += worldOriginY;
		x2 += worldOriginX;
		y2 += worldOriginY;
		x3 += worldOriginX;
		y3 += worldOriginY;
		x4 += worldOriginX;
		y4 += worldOriginY;

		final float invTexWidth = invTexWidth();
		final float invTexHeight = invTexHeight();

		float u = srcX * invTexWidth;
		float v = (srcY + srcHeight) * invTexHeight;
		float u2 = (srcX + srcWidth) * invTexWidth;
		float v2 = srcY * invTexHeight;

		if (flipX) {
			float tmp = u;
			u = u2;
			u2 = tmp;
		}

		if (flipY) {
			float tmp = v;
			v = v2;
			v2 = tmp;
		}

		final float color = packedColor();

		quad(texture, x1, y1, color, u, v, x2, y2, color, u, v2, x3, y3, color, u2, v2, x4, y4, color, u2, v);
	}

	default void draw(Texture texture, float x, float y, float width, float height, int srcX, int srcY, int srcWidth, int srcHeight, boolean flipX, boolean flipY) {
		validate(false, false);
		validate(texture);

		final float invTexWidth = invTexWidth();
		final float invTexHeight = invTexHeight();

		float u = srcX * invTexWidth;
		float v = (srcY + srcHeight) * invTexHeight;
		float u2 = (srcX + srcWidth) * invTexWidth;
		float v2 = srcY * invTexHeight;
		final float fx2 = x + width;
		final float fy2 = y + height;

		if (flipX) {
			float tmp = u;
			u = u2;
			u2 = tmp;
		}

		if (flipY) {
			float tmp = v;
			v = v2;
			v2 = tmp;
		}

		final float color = packedColor();

		quad(texture, x, y, color, u, v, x, fy2, color, u, v2, fx2, fy2, color, u2, v2, fx2, y, color, u2, v);
	}

	default void draw(Texture texture, float x, float y, int srcX, int srcY, int srcWidth, int srcHeight) {
		validate(false, false);
		validate(texture);

		final float invTexWidth = invTexWidth();
		final float invTexHeight = invTexHeight();

		final float u = srcX * invTexWidth;
		final float v = (srcY + srcHeight) * invTexHeight;
		final float u2 = (srcX + srcWidth) * invTexWidth;
		final float v2 = srcY * invTexHeight;
		final float fx2 = x + srcWidth;
		final float fy2 = y + srcHeight;

		final float color = packedColor();

		quad(texture, x, y, color, u, v, x, fy2, color, u, v2, fx2, fy2, color, u2, v2, fx2, y, color, u2, v);
	}

	default void draw(Texture texture, float x, float y, float width, float height, float u, float v, float u2, float v2) {
		validate(false, false);
		validate(texture);

		final float fx2 = x + width;
		final float fy2 = y + height;

		final float color = packedColor();

		quad(texture, x, y, color, u, v, x, fy2, color, u, v2, fx2, fy2, color, u2, v2, fx2, y, color, u2, v);
	}

	default void draw(Texture texture, float x, float y) {
		draw(texture, x, y, texture.getWidth(), texture.getHeight());
	}

	default void draw(Texture texture, float x, float y, float width, float height) {
		validate(false, false);
		validate(texture);

		final float fx2 = x + width;
		final float fy2 = y + height;
		final float u = 0;
		final float v = 1;
		final float u2 = 1;
		final float v2 = 0;

		final float color = packedColor();

		quad(texture, x, y, color, u, v, x, fy2, color, u, v2, fx2, fy2, color, u2, v2, fx2, y, color, u2, v);
	}

	void draw(Texture texture, float[] vertices, int offset, int count);

	default void draw(TextureRegion region, float x, float y) {
		draw(region, x, y, region.getRegionWidth(), region.getRegionHeight());
	}

	default void draw(TextureRegion region, float x, float y, float width, float height) {
		validate(false, false);

		final Texture texture = region.getTexture();
		validate(texture);

		final float fx2 = x + width;
		final float fy2 = y + height;
		final float u = region.getU();
		final float v = region.getV2();
		final float u2 = region.getU2();
		final float v2 = region.getV();

		final float color = packedColor();

		quad(texture, x, y, color, u, v, x, fy2, color, u, v2, fx2, fy2, color, u2, v2, fx2, y, color, u2, v);
	}

	default void draw(TextureRegion region, float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float rotation) {
		validate(false, false);

		final Texture texture = region.getTexture();
		validate(texture);

		final float worldOriginX = x + originX;
		final float worldOriginY = y + originY;
		float fx = -originX;
		float fy = -originY;
		float fx2 = width - originX;
		float fy2 = height - originY;

		if (scaleX != 1 || scaleY != 1) {
			fx *= scaleX;
			fy *= scaleY;
			fx2 *= scaleX;
			fy2 *= scaleY;
		}

		final float p1x = fx;
		final float p1y = fy;
		final float p2x = fx;
		final float p2y = fy2;
		final float p3x = fx2;
		final float p3y = fy2;
		final float p4x = fx2;
		final float p4y = fy;

		float x1;
		float y1;
		float x2;
		float y2;
		float x3;
		float y3;
		float x4;
		float y4;

		if (rotation != 0) {
			final float cos = MathUtils.cosDeg(rotation);
			final float sin = MathUtils.sinDeg(rotation);

			x1 = cos * p1x - sin * p1y;
			y1 = sin * p1x + cos * p1y;

			x2 = cos * p2x - sin * p2y;
			y2 = sin * p2x + cos * p2y;

			x3 = cos * p3x - sin * p3y;
			y3 = sin * p3x + cos * p3y;

			x4 = x1 + (x3 - x2);
			y4 = y3 - (y2 - y1);
		} else {
			x1 = p1x;
			y1 = p1y;

			x2 = p2x;
			y2 = p2y;

			x3 = p3x;
			y3 = p3y;

			x4 = p4x;
			y4 = p4y;
		}

		x1 += worldOriginX;
		y1 += worldOriginY;
		x2 += worldOriginX;
		y2 += worldOriginY;
		x3 += worldOriginX;
		y3 += worldOriginY;
		x4 += worldOriginX;
		y4 += worldOriginY;

		final float u = region.getU();
		final float v = region.getV2();
		final float u2 = region.getU2();
		final float v2 = region.getV();

		final float color = packedColor();

		quad(texture, x1, y1, color, u, v, x2, y2, color, u, v2, x3, y3, color, u2, v2, x4, y4, color, u2, v);
	}

	default void draw(TextureRegion region, float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float rotation, boolean clockwise) {
		validate(false, false);

		final Texture texture = region.getTexture();
		validate(texture);

		final float worldOriginX = x + originX;
		final float worldOriginY = y + originY;
		float fx = -originX;
		float fy = -originY;
		float fx2 = width - originX;
		float fy2 = height - originY;

		if (scaleX != 1 || scaleY != 1) {
			fx *= scaleX;
			fy *= scaleY;
			fx2 *= scaleX;
			fy2 *= scaleY;
		}

		final float p1x = fx;
		final float p1y = fy;
		final float p2x = fx;
		final float p2y = fy2;
		final float p3x = fx2;
		final float p3y = fy2;
		final float p4x = fx2;
		final float p4y = fy;

		float x1;
		float y1;
		float x2;
		float y2;
		float x3;
		float y3;
		float x4;
		float y4;

		if (rotation != 0) {
			final float cos = MathUtils.cosDeg(rotation);
			final float sin = MathUtils.sinDeg(rotation);

			x1 = cos * p1x - sin * p1y;
			y1 = sin * p1x + cos * p1y;

			x2 = cos * p2x - sin * p2y;
			y2 = sin * p2x + cos * p2y;

			x3 = cos * p3x - sin * p3y;
			y3 = sin * p3x + cos * p3y;

			x4 = x1 + (x3 - x2);
			y4 = y3 - (y2 - y1);
		} else {
			x1 = p1x;
			y1 = p1y;

			x2 = p2x;
			y2 = p2y;

			x3 = p3x;
			y3 = p3y;

			x4 = p4x;
			y4 = p4y;
		}

		x1 += worldOriginX;
		y1 += worldOriginY;
		x2 += worldOriginX;
		y2 += worldOriginY;
		x3 += worldOriginX;
		y3 += worldOriginY;
		x4 += worldOriginX;
		y4 += worldOriginY;

		float u1, v1, u2, v2, u3, v3, u4, v4;
		if (clockwise) {
			u1 = region.getU2();
			v1 = region.getV2();
			u2 = region.getU();
			v2 = region.getV2();
			u3 = region.getU();
			v3 = region.getV();
			u4 = region.getU2();
			v4 = region.getV();
		} else {
			u1 = region.getU();
			v1 = region.getV();
			u2 = region.getU2();
			v2 = region.getV();
			u3 = region.getU2();
			v3 = region.getV2();
			u4 = region.getU();
			v4 = region.getV2();
		}

		final float color = packedColor();

		quad(texture, x1, y1, color, u1, v1, x2, y2, color, u2, v2, x3, y3, color, u3, v3, x4, y4, color, u4, v4);
	}

	default void draw(TextureRegion region, float width, float height, Affine2 transform) {
		validate(false, false);

		final Texture texture = region.getTexture();
		validate(texture);

		final float x1 = transform.m02;
		final float y1 = transform.m12;
		final float x2 = transform.m01 * height + transform.m02;
		final float y2 = transform.m11 * height + transform.m12;
		final float x3 = transform.m00 * width + transform.m01 * height + transform.m02;
		final float y3 = transform.m10 * width + transform.m11 * height + transform.m12;
		final float x4 = transform.m00 * width + transform.m02;
		final float y4 = transform.m10 * width + transform.m12;

		final float u = region.getU();
		final float v = region.getV2();
		final float u2 = region.getU2();
		final float v2 = region.getV();

		final float color = packedColor();

		quad(texture, x1, y1, color, u, v, x2, y2, color, u, v2, x3, y3, color, u2, v2, x4, y4, color, u2, v);
	}

	void flush();

	Blending blending();

	void blending(Blending blending);

	Matrix4 projection();

	void projection(Matrix4 projection);

	void projectionOrthogonal(float x, float y, float width, float height);

	void projectionScreen();

	Matrix4 transform();

	void transform(Matrix4 transform);

	void transformOrthogonal(float x, float y, float width, float height);

	void transformReset();

	void shader(ShaderProgram shader);

	ShaderProgram shader();

	boolean drawing();

	void dispose();

}
