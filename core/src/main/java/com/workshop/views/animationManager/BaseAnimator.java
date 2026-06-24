package com.workshop.views.animationManager;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.workshop.views.animationManager.enums.AnimationMetaData;

import java.util.ArrayList;
import java.util.List;

public abstract class BaseAnimator {

    // نگهداری تکسچرها برای جلوگیری از نشت حافظه
    private final List<Texture> texturesToDispose = new ArrayList<>();

    // این متد برای تمام بچه‌ها (Knight, Enemy, Effect) قابل استفاده است
    protected Animation<TextureRegion> createAnimation(AnimationMetaData data, float frameDuration) {
        Texture sheet = new Texture(data.getFilePath());
        texturesToDispose.add(sheet);

        int frameWidth = sheet.getWidth() / data.getColumns();
        int frameHeight = sheet.getHeight() / data.getRows();

        TextureRegion[][] temp = TextureRegion.split(sheet, frameWidth, frameHeight);
        Array<TextureRegion> frames = new Array<>(data.getFrameCount());

        int index = 0;
        for (int i = 0; i < data.getRows(); i++) {
            for (int j = 0; j < data.getColumns(); j++) {
                if (index < data.getFrameCount()) {
                    frames.add(temp[i][j]);
                    index++;
                }
            }
        }
        return new Animation<>(frameDuration, frames);
    }

    public void dispose() {
        for (Texture texture : texturesToDispose) {
            texture.dispose();
        }
    }
}
