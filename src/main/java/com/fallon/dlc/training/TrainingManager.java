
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

    private TrainingManager() {
    }

    // Начать запись обучения
    public static void startTraining() {
      TrainingFakePlayer.spawn();
        recording = true;
        samples.clear();
    }

    // Остановить запись обучения
    public static void stopTraining() {
      TrainingFakePlayer.remove();
        recording = false;
    }

    // Проверить состояние записи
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

        TrainingSample sample = new TrainingSample(
                targetType,
                yaw,
                pitch,
                distance,
                forward,
                sideways,
                sprinting,
                onGround,
                attacking
        );

        samples.add(sample);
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

    // Загрузить модель
    public static boolean loadModel() {
        if (!Files.exists(MODEL_PATH)) {
            return false;
        }

        try (Reader reader = Files.newBufferedReader(MODEL_PATH)) {
            TrainingData data = GSON.fromJson(
                    reader,
                    TrainingData.class
            );

            samples.clear();

            if (data != null && data.samples != null) {
                samples.addAll(data.samples);
            }

            recording = false;
            return true;

        } catch (Exception exception) {
            exception.printStackTrace();
            return false;
        }
    }

    // Удалить все обучающие данные
    public static void resetTraining() {
        recording = false;
        samples.clear();

        try {
            Files.deleteIfExists(MODEL_PATH);
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }

    // Получить количество записанных примеров
    public static int getSampleCount() {
        return samples.size();
    }

    // Получить сохранённые примеры
    public static List<TrainingSample> getSamples() {
        return Collections.unmodifiableList(samples);
    }

    // Данные всей модели
    private static class TrainingData {
        private List<TrainingSample> samples = new ArrayList<>();
    }

    // Один пример поведения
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
