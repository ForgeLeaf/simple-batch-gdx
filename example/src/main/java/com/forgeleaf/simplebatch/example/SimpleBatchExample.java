package com.forgeleaf.simplebatch.example;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.forgeleaf.simplebatch.SimpleBatch;

import java.util.ArrayList;
import java.util.List;

public final class SimpleBatchExample extends ApplicationAdapter {

	public static void main(String[] args) {
		Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
		config.setTitle("https://github.com/ForgeLeaf/simple-batch-gdx Example");
		config.setWindowedMode(800, 500);
		new Lwjgl3Application(new SimpleBatchExample(), config);
	}

	private SimpleBatch batch;
	private Viewport viewport;

	private List<Texture> textures;
	private List<Fruit> fruits;

	@Override
	public void create() {
		batch = SimpleBatch.create();
		viewport = new FitViewport(8, 5);

		textures = new ArrayList<>();
		for (String asset : new String[]{"apple", "bill", "cherry", "hen", "pear", "ruby"})
			textures.add(new Texture(Gdx.files.internal(asset + ".png")));

		fruits = new ArrayList<>();
		for (int x = 0; x <= viewport.getWorldWidth(); x++)
			for (int y = 0; y <= viewport.getWorldHeight(); y++)
				fruits.add(new Fruit(textures.get(x % textures.size()), new Vector2(x, y)));
	}

	@Override
	public void resize(int width, int height) {
		viewport.update(width, height, true);
	}

	@Override
	public void render() {
		float delta = Gdx.graphics.getDeltaTime();
		float w = viewport.getWorldWidth();
		float h = viewport.getWorldHeight();

		// Updating fruits
		for (Fruit fruit : fruits)
			fruit.update(delta, w);

		// Setup drawing
		ScreenUtils.clear(0, 0, 0, 1);
		viewport.apply(true);
		batch.projection(viewport.getCamera().combined);

		// Drawing our fruits
		batch.begin();
		for (Fruit fruit : fruits)
			fruit.draw(batch);
		batch.end();

		// Drawing a grid
		batch.begin();
		for (float x = 0; x <= w; x++)
			batch.line(x, 0, x, h, 1f, Color.RED);
		for (float y = 0; y <= h; y++)
			batch.line(0, y, w, y, 1f, Color.RED);
		batch.end();
	}

	@Override
	public void dispose() {
		batch.dispose();
		for (Texture texture : textures)
			texture.dispose();
	}

}
