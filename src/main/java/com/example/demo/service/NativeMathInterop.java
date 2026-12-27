package com.example.demo.service;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

import org.springframework.stereotype.Component;

@Component
public class NativeMathInterop {

    private final MethodHandle cubeRoot;

    public NativeMathInterop() {
        MethodHandle handle = null;
        try {
            Linker linker = Linker.nativeLinker();
            SymbolLookup lookup = SymbolLookup.loaderLookup();
            SymbolLookup defaults = linker.defaultLookup();
            var symbol = lookup.find("cbrt").or(() -> defaults.find("cbrt"));
            if (symbol.isPresent()) {
                handle = linker.downcallHandle(symbol.get(),
                        FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_DOUBLE));
            }
        } catch (Throwable _) {
            handle = null;
        }
        this.cubeRoot = handle;
    }

    public double cubeRoot(double value) {
        if (cubeRoot == null) {
            return Math.cbrt(value);
        }
        try {
            return (double) cubeRoot.invokeExact(value);
        } catch (Throwable _) {
            return Math.cbrt(value);
        }
    }

    public boolean isNativeLinked() {
        return cubeRoot != null;
    }
}
