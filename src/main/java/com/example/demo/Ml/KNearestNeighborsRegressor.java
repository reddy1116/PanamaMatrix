package com.example.demo.Ml;

import java.util.Arrays;

public final class KNearestNeighborsRegressor {

    private final double[][] features;
    private final double[] targets;
    private final int neighbors;

    public KNearestNeighborsRegressor(double[][] features, double[] targets, int neighbors) {
        if (features == null || targets == null || features.length == 0 || features.length != targets.length
                || neighbors < 1 || features[0] == null || features[0].length == 0) {
            throw new IllegalArgumentException("Training data and neighbor count must be valid");
        }
        int featureCount = features[0].length;
        this.features = new double[features.length][featureCount];
        this.targets = targets.clone();
        for (int row = 0; row < features.length; row++) {
            if (features[row] == null || features[row].length != featureCount || !Double.isFinite(targets[row])) {
                throw new IllegalArgumentException("Training data must have consistent finite values");
            }
            for (int column = 0; column < featureCount; column++) {
                if (!Double.isFinite(features[row][column])) {
                    throw new IllegalArgumentException("Training data must have consistent finite values");
                }
                this.features[row][column] = features[row][column];
            }
        }
        this.neighbors = Math.min(neighbors, features.length);
    }

    public double predict(double[] input) {
        if (input == null || input.length != features[0].length) {
            throw new IllegalArgumentException("Prediction input must match the trained feature count");
        }
        for (double value : input) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Prediction input must contain finite values");
            }
        }

        double[] nearestDistances = new double[neighbors];
        double[] nearestTargets = new double[neighbors];
        Arrays.fill(nearestDistances, Double.POSITIVE_INFINITY);
        for (int row = 0; row < features.length; row++) {
            double distance = squaredDistance(features[row], input);
            for (int neighbor = 0; neighbor < neighbors; neighbor++) {
                if (distance < nearestDistances[neighbor]) {
                    for (int shift = neighbors - 1; shift > neighbor; shift--) {
                        nearestDistances[shift] = nearestDistances[shift - 1];
                        nearestTargets[shift] = nearestTargets[shift - 1];
                    }
                    nearestDistances[neighbor] = distance;
                    nearestTargets[neighbor] = targets[row];
                    break;
                }
            }
        }

        double weightedTargets = 0.0;
        double totalWeight = 0.0;
        for (int neighbor = 0; neighbor < neighbors; neighbor++) {
            if (nearestDistances[neighbor] == 0.0) {
                return nearestTargets[neighbor];
            }
            double weight = 1.0 / nearestDistances[neighbor];
            weightedTargets += nearestTargets[neighbor] * weight;
            totalWeight += weight;
        }
        return weightedTargets / totalWeight;
    }

    private double squaredDistance(double[] left, double[] right) {
        double distance = 0.0;
        for (int feature = 0; feature < left.length; feature++) {
            double difference = left[feature] - right[feature];
            distance += difference * difference;
        }
        return distance;
    }
}