package com.example.demo.cli;

import java.util.Arrays;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.example.demo.service.NativeMathInterop;

@Component
public class PanamaMatrixCli implements ApplicationRunner {

    private final NativeMathInterop nativeMathInterop;

    public PanamaMatrixCli(NativeMathInterop nativeMathInterop) {
        this.nativeMathInterop = nativeMathInterop;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        if (!arguments.containsOption("benchmark")) {
            return;
        }
        int iterations = integerOption(arguments, "iterations", 1_000_000);
        long start = System.nanoTime();
        double checksum = 0.0;
        for (int i = 1; i <= iterations; i++) {
            checksum += nativeMathInterop.cubeRoot(i);
        }
        double elapsedMillis = (System.nanoTime() - start) / 1_000_000.0;
        double throughput = iterations / (elapsedMillis / 1_000.0);
        System.out.printf(
                "PanamaMatrix native math benchmark%niterations=%d elapsed=%.3f ms throughput=%.0f ops/s native-linked=%s checksum=%.6f%n",
                iterations, elapsedMillis, throughput, nativeMathInterop.isNativeLinked(), checksum);
    }

    private int integerOption(ApplicationArguments arguments, String name, int defaultValue) {
        if (!arguments.containsOption(name)) {
            return defaultValue;
        }
        try {
            String value = Arrays.stream(arguments.getOptionValues(name).getFirst().split(",")).findFirst()
                    .orElse(Integer.toString(defaultValue));
            return Integer.parseInt(value);
        } catch (RuntimeException exception) {
            return defaultValue;
        }
    }
}
