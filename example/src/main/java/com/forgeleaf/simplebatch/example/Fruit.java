package com.forgeleaf.simplebatch.example;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.forgeleaf.simplebatch.SimpleBatch;

public class Fruit {

	private final TextureRegion textureRegion;
	private final Vector2 position;
	private final boolean left;

	private final float width;
	private final float height;

	private float rotation;
	private float scale;

	private float multiplier;
	private final float speed;

	public Fruit(Texture texture, Vector2 position) {
		this.textureRegion = new TextureRegion(texture);
		this.position = position;
		this.left = MathUtils.randomBoolean();
		this.speed = 0.25f + MathUtils.random(0.25f, 1f);

		width = 0.5f;
		height = 0.5f;
		scale = 1f;
		multiplier = 1f;
	}

	public void update(float delta, float worldWidth) {
		rotation += delta * multiplier * speed * 360f;

		// Scale oscillation
		scale += delta * multiplier * speed;
		if (scale < 1f || scale > 2f)
			multiplier = -multiplier;

		// Movement
		if (left)
			position.x -= delta * speed;
		else
			position.x += delta * speed;

		// Wrapping (position is bottom-left)
		if (left && position.x + width < 0) {
			// fully left offscreen → reappear on right
			position.x = worldWidth;
		} else if (!left && position.x > worldWidth) {
			// fully right offscreen → reappear on left
			position.x = -width;
		}
	}

	public void draw(SimpleBatch batch) {
		batch.draw(
				textureRegion,
				position.x, position.y,
				width / 2f, height / 2f,
				width, height,
				scale, scale,
				rotation
		);
	}

}
