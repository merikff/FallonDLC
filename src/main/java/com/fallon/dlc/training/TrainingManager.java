
package com.fallon.dlc.training;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TrainingManager {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private static final Path MODEL_PATH =
            FabricLoader.getInstance()
                    .getConfigDir()
                    .resolve("fallondlc")
                    .resolve("training.json");

    private static final List<TrainingSample> samples =
            new ArrayList<>();

    private static boolean recording = false;
    private static boolean replaying = false;
    private static int replayIndex = 0;

    private TrainingManager() {
    }

    // Начать запись обучения
    public static void startTraining() {
        stopReplay();
        TrainingFakePlayer.spawn();

        samples.clear();
        recording = true;
    }

    // Остановить запись обучения
    public static void stopTraining() {
        TrainingFakePlayer.remove();
        recording = false;
    }

    public static boolean isRecording() {
        return recording;
    }

    // Записать один пример поведения
    public static void recordSample(
            String targetType,
            float yaw,
            float pitch,
            double distance,
            float forward,
            float sideways,
            boolean sprinting,
            boolean onGround,
            boolean attacking
    ) {
        if (!recording) {
            return;
        }

        samples.add(new TrainingSample(
                targetType,
                yaw,
                pitch,
                distance,
                forward,
                sideways,
                sprinting,
                onGround,
                attacking
        ));
    }

    // Сохранить модель
    public static boolean saveModel() {
        try {
            Files.createDirectories(MODEL_PATH.getParent());

            TrainingData data = new TrainingData();
            data.samples = new ArrayList<>(samples);

            try (Writer writer = Files.newBufferedWriter(MODEL_PATH)) {
                GSON.toJson(data, writer);
            }

            return true;
        } catch (IOException exception) {
            exception.printStackTrace();
            return false;
        }
    }

    // Загрузить модель из файла
    public static boolean loadModel() {
        if (!Files.exists(MODEL_PATH)) {
            return false;
        }

        try (Reader reader = Files.newBufferedReader(MODEL_PATH)) {
            TrainingData data = GSON.fromJson(
                    reader,
                    TrainingData.class
            );

            if (data == null || data.samples == null) {
                return false;
            }

            samples.clear();
            samples.addAll(data.samples);

            recording = false;
            stopReplay();

            return !samples.isEmpty();
        } catch (Exception exception) {
            exception.printStackTrace();
            return false;
        }
    }

    // Активировать записанный профиль
    public static boolean startReplay() {
        stopTraining();
        stopReplay();

        // Если текущая запись пуста, загружаем сохранённую модель
        if (samples.isEmpty() && !loadModel()) {
            return false;
        }

        if (samples.isEmpty()) {
            return false;
        }

        replayIndex = 0;
        replaying = true;
        return true;
    }

    // Остановить воспроизведение
    public static void stopReplay() {
        replaying = false;
        replayIndex = 0;
    }

    public static boolean isReplayActive() {
        return replaying;
    }

    // Получить следующий пример для KillAura
    public static TrainingSample getNextReplaySample() {
        if (!replaying) {
            return null;
        }

        if (replayIndex >= samples.size()) {
            stopReplay();
            return null;
        }

        TrainingSample sample = samples.get(replayIndex);
        replayIndex++;

        if (replayIndex >= samples.size()) {
            // Последний пример ещё возвращается вызывающему коду.
            // Следующий запрос завершит Replay.
        }

        return sample;
    }

    public static int getReplayIndex() {
        return replayIndex;
    }

    public static int getReplaySampleCount() {
        return samples.size();
    }

    // Удалить все обучающие данные
    public static void resetTraining() {
        stopTraining();
        stopReplay();
        samples.clear();

        try {
            Files.deleteIfExists(MODEL_PATH);
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }

    public static int getSampleCount() {
        return samples.size();
    }

    public static List<TrainingSample> getSamples() {
        return Collections.unmodifiableList(samples);
    }

    private static class TrainingData {
        private List<TrainingSample> samples = new ArrayList<>();
    }

    public static class TrainingSample {

        public String targetType;

        public float yaw;
        public float pitch;

        public double distance;

        public float forward;
        public float sideways;

        public boolean sprinting;
        public boolean onGround;
        public boolean attacking;

        public TrainingSample(
                String targetType,
                float yaw,
                float pitch,
                double distance,
                float forward,
                float sideways,
                boolean sprinting,
                boolean onGround,
                boolean attacking
        ) {
            this.targetType = targetType;
            this.yaw = yaw;
            this.pitch = pitch;
            this.distance = distance;
            this.forward = forward;
            this.sideways = sideways;
            this.sprinting = sprinting;
            this.onGround = onGround;
            this.attacking = attacking;
        }
    }
}
