package com.neooptifine.fabric.ui;

interface ClassicSliderAdapter<T> {
    double toSliderValue(T value);

    T fromSliderValue(double sliderValue);
}
