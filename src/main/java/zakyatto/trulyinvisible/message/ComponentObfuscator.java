package zakyatto.trulyinvisible.message;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.jspecify.annotations.Nullable;

/**
 * Finds and replaces identifying parts of chat components, independent of the message text.
 *
 * <p>Vanilla builds every entity name with {@code Entity#getDisplayName()}, whose outermost component
 * (which already contains the team prefix, suffix and color) carries a {@link HoverEvent.ShowEntity}
 * with the entity's UUID. Item names carry a {@link HoverEvent.ShowItem}. Replacing those components
 * whole removes the name, the team decoration and all hover, click and insertion data at once.
 */
public final class ComponentObfuscator {
	private static final String PLACEHOLDER = "????????";
	private static final Style OBFUSCATED = Style.EMPTY.withObfuscated(true);

	private ComponentObfuscator() {
	}

	/**
	 * Collects the UUIDs of all entities referenced by the component tree (including translation
	 * arguments and text hover contents) that match the predicate.
	 */
	public static Set<UUID> findEntities(Component component, Predicate<UUID> filter) {
		Set<UUID> found = new HashSet<>(2);
		collect(component, filter, found);
		return found;
	}

	private static void collect(Component component, Predicate<UUID> filter, Set<UUID> found) {
		HoverEvent hover = component.getStyle().getHoverEvent();
		if (hover instanceof HoverEvent.ShowEntity(HoverEvent.EntityTooltipInfo info)) {
			if (!found.contains(info.uuid) && filter.test(info.uuid)) {
				found.add(info.uuid);
			}
		} else if (hover instanceof HoverEvent.ShowText(Component text)) {
			collect(text, filter, found);
		}

		if (component.getContents() instanceof TranslatableContents translatable) {
			for (Object arg : translatable.getArgs()) {
				if (arg instanceof Component argComponent) {
					collect(argComponent, filter, found);
				}
			}
		}
		for (Component sibling : component.getSiblings()) {
			collect(sibling, filter, found);
		}
	}

	/**
	 * Returns a copy of the component in which every component referring to one of the given entities,
	 * and (if {@code hideItems}) every item name, is replaced by an obfuscated fixed-length placeholder.
	 * Unchanged subtrees are shared with the original rather than copied.
	 */
	public static Component obfuscate(Component component, Set<UUID> entities, boolean hideItems) {
		Component result = transform(component, entities, hideItems);
		return result != null ? result : component;
	}

	/**
	 * Returns the transformed component, or {@code null} if nothing in this subtree changed.
	 */
	private static @Nullable Component transform(Component component, Set<UUID> entities, boolean hideItems) {
		Style style = component.getStyle();
		HoverEvent hover = style.getHoverEvent();
		if (hover instanceof HoverEvent.ShowEntity(HoverEvent.EntityTooltipInfo info) && entities.contains(info.uuid)) {
			return Component.literal(PLACEHOLDER).setStyle(OBFUSCATED);
		}
		if (hideItems && hover instanceof HoverEvent.ShowItem) {
			return Component.literal("[")
				.append(Component.literal(PLACEHOLDER).setStyle(OBFUSCATED))
				.append("]");
		}

		boolean changed = false;
		if (hover instanceof HoverEvent.ShowText(Component text)) {
			Component newText = transform(text, entities, hideItems);
			if (newText != null) {
				style = style.withHoverEvent(new HoverEvent.ShowText(newText));
				changed = true;
			}
		}

		ComponentContents contents = component.getContents();
		if (contents instanceof TranslatableContents translatable) {
			Object[] args = translatable.getArgs();
			Object[] newArgs = null;
			for (int i = 0; i < args.length; i++) {
				if (args[i] instanceof Component arg) {
					Component newArg = transform(arg, entities, hideItems);
					if (newArg != null) {
						if (newArgs == null) {
							newArgs = args.clone();
						}
						newArgs[i] = newArg;
					}
				}
			}
			if (newArgs != null) {
				contents = new TranslatableContents(translatable.getKey(), translatable.getFallback(), newArgs);
				changed = true;
			}
		}

		List<Component> siblings = component.getSiblings();
		Component[] newSiblings = null;
		for (int i = 0; i < siblings.size(); i++) {
			Component newSibling = transform(siblings.get(i), entities, hideItems);
			if (newSibling != null) {
				if (newSiblings == null) {
					newSiblings = siblings.toArray(Component[]::new);
				}
				newSiblings[i] = newSibling;
			}
		}
		if (newSiblings != null) {
			changed = true;
		}

		if (!changed) {
			return null;
		}
		MutableComponent copy = MutableComponent.create(contents).setStyle(style);
		for (Component sibling : newSiblings != null ? List.of(newSiblings) : siblings) {
			copy.append(sibling);
		}
		return copy;
	}
}
