package io.github.mykytovych.furryworld.entity;

/** A mob with a few fur colors. */
public interface VariantMob<V> {
    V getVariant();

    void setVariant(V variant);
}
