/**
 * Client-side code.
 *
 * Client-only code: renderers, models, screens, particle providers, key mappings and the client event
 * handlers.
 *
 * <p>Nothing in this package may be referenced from common code. The classes are annotated with
 * {@code @OnlyIn(Dist.CLIENT)} where NeoForge requires it, and the ones registered through
 * {@code RegisterClient*Event} are only touched from the client event bus.
 */
package com.kulisaiji.blue_skies.client;
