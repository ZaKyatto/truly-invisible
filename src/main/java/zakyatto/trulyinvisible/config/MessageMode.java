package zakyatto.trulyinvisible.config;

/**
 * How death, kill and advancement messages involving an invisible player are broadcast.
 */
public enum MessageMode {
	/** Messages are sent unchanged. */
	VANILLA,
	/** Identifying parts (names, team decoration, the killer's item) are replaced by obfuscated placeholders. */
	OBFUSCATE,
	/** Messages are not broadcast at all. */
	HIDE
}
