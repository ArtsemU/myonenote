/**
 * Application entry point and wiring of the modules.
 *
 * <p>The only module that sees {@code core}, {@code storage} and {@code desktop} together.
 * Must not be here: business rules (they belong to {@code core}), UI elements
 * (they belong to {@code desktop}), file format (it belongs to {@code storage}).
 */
package io.github.artsemu.myonenote.app;
