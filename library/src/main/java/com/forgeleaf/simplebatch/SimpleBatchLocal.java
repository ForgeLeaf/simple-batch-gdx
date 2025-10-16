package com.forgeleaf.simplebatch;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;

import static com.badlogic.gdx.math.Matrix4.M00;

public final class SimpleBatchLocal {
	
	private final Vector2 vector = new Vector2();
	
	float spaceFactor = 1f;
	
	Vector2 zero() {
		return vector.set(0f, 0f);
	}
	
	Vector2 rotate(float length, float angle) {
		return vector.set(length, 0f).rotateDeg(angle);
	}
	
	void update(Matrix4 projection) {
		spaceFactor(2f / (projection.val[M00] * Gdx.graphics.getWidth()));
	}
	
	public void spaceFactor(float spaceFactor) {
		this.spaceFactor = spaceFactor;
	}
	
	public float spaceFactor() {
		return spaceFactor;
	}
	
	SimpleBatchLocal() {}
	
}
