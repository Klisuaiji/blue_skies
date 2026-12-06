/**
 * Mixin call targets.
 *
 * Static helpers that mixins delegate to.
 *
 * <p>A mixin should only locate the injection point and forward the call; all of the logic lives in
 * the matching class here. This keeps the mixins short, makes the behaviour testable outside of a
 * transformed game, and means a changed Minecraft signature breaks one obvious place instead of a
 * dozen anonymous mixin bodies.
 *
 * <p>Every class is named after the vanilla class it hooks ({@code PlayerHooks} for
 * {@code PlayerEntityMixin}, {@code LevelRendererHooks} for {@code LevelRendererMixin}, and so on).
 */
package com.kulisaiji.blue_skies.asm_hooks;
