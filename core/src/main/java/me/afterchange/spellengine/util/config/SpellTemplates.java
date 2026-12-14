package me.afterchange.spellengine.util.config;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.config.usage.ConfigUsage;
import me.afterchange.spellengine.util.config.usage.TrackedYamlConfiguration;

/**
 * Spell templates: a group of spells written once with {@code ${parameter}} holes, that a spell fills in.
 * <pre>
 * templates:
 *   bolt:
 *     params:                 # default values
 *       color: FF0000
 *     spells:
 *       "${id}":              # ${id} is the name of the spell that uses the template
 *         spell-class: ".MultiSpell"
 *         spells: ["${id}_projectile"]
 *       "${id}_projectile":
 *         ...
 *
 * fire-bolt:
 *   template: bolt
 *   params:
 *     color: FF8000
 *   name: Fire bolt           # any other key is merged over the template's "${id}" spell
 * </pre>
 * A template may have {@code presets}: named sets of parameters, that a spell picks with {@code preset: <name>}.
 * Its own {@code params} still win over the preset's.
 * A string that is only {@code ${p}} becomes the parameter's value, whatever its type (a list, a number...); a list
 * element that is only {@code ${p}} with a list value is replaced by the list's elements. Elsewhere {@code ${p}} is
 * replaced by the value as text. Keys are filled in too. The spells a template creates may use templates in turn.
 */
public final class SpellTemplates {

	public static final String SECTION = "templates";

	private static final String TEMPLATE_KEY = "template";
	private static final String PARAMS_KEY = "params";
	private static final String PRESET_KEY = "preset";
	private static final String MAIN_SPELL = "${id}";
	private static final Pattern PARAMETER = Pattern.compile("\\$\\{([A-Za-z0-9_.-]+)}");

	private record Template(String name, Map<String, Object> params, Map<String, Object> presets, Map<String, Object> spells,
							TrackedYamlConfiguration file, String fileName) {}

	/**
	 * A spell a template creates, and the spell of the template it comes from.
	 */
	private record Created(Map<String, Object> body, Template template, String templateSpell) {}

	private static final class TemplateException extends Exception {

		private TemplateException(String message) {
			super(message);
		}

	}

	private final Map<String, Template> templates = new LinkedHashMap<>();

	/**
	 * Reads the templates of a file's {@code templates} section. A template defined again in a later file replaces it.
	 */
	public void add(TrackedYamlConfiguration file, String fileName) {
		ConfigurationSection section = file.getConfigurationSection(SECTION);
		if (section == null) {
			SpellEngine.error("'" + SECTION + "' in " + fileName + " must be a section of templates.");
			return;
		}

		for (String name : section.getKeys(false)) {
			ConfigurationSection template = section.getConfigurationSection(name);
			if (template == null) {
				SpellEngine.error("Template '" + name + "' in " + fileName + " must be a section.");
				continue;
			}

			ConfigurationSection spells = template.getConfigurationSection("spells");
			if (spells == null) {
				SpellEngine.error("Template '" + name + "' in " + fileName + " has no 'spells' section.");
				continue;
			}
			if (!spells.contains(MAIN_SPELL, true)) {
				SpellEngine.error("Template '" + name + "' in " + fileName + " has no \"" + MAIN_SPELL + "\" spell, the one a spell using it becomes.");
				continue;
			}

			ConfigurationSection params = template.getConfigurationSection(PARAMS_KEY);
			Map<String, Object> defaults = params == null ? new LinkedHashMap<>() : toMap(params);

			ConfigurationSection presets = template.getConfigurationSection("presets");
			Map<String, Object> presetMap = presets == null ? new LinkedHashMap<>() : toMap(presets);

			Template old = templates.put(name, new Template(name, defaults, presetMap, toMap(spells), file, fileName));
			if (old != null && !old.fileName().equals(fileName))
				SpellEngine.error("Template '" + name + "' is defined in " + old.fileName() + " and " + fileName + ": the one in " + fileName + " is used.");
		}
	}

	/**
	 * Replaces every spell of the main configuration that uses a template with the spells the template creates.
	 */
	public void expand(TrackedYamlConfiguration main, ConfigUsage usage) {
		ConfigurationSection spells = main.getConfigurationSection("spells");
		if (spells == null) return;

		// Spells written by hand: a template does not replace them.
		Set<String> written = new HashSet<>(spells.getKeys(false));
		List<String> users = new ArrayList<>();
		for (String name : written) {
			if (spells.isConfigurationSection(name) && spells.isString(name + "." + TEMPLATE_KEY)) users.add(name);
		}

		for (String id : users) {
			Map<String, Object> spell = toMap(spells.getConfigurationSection(id));
			usage.markUsed("spells." + id + "." + TEMPLATE_KEY);
			usage.markUsed("spells." + id + "." + PARAMS_KEY);
			usage.markUsed("spells." + id + "." + PRESET_KEY);

			Map<String, Created> created = new LinkedHashMap<>();
			try {
				instantiate(id, spell, new ArrayDeque<>(), created);
			} catch (TemplateException e) {
				SpellEngine.error("Spell '" + id + "' not loaded: " + e.getMessage());
				spells.set(id, null);
				continue;
			}

			for (Map.Entry<String, Created> entry : created.entrySet()) {
				String name = entry.getKey();
				Created spellCreated = entry.getValue();
				if (!name.equals(id) && written.contains(name)) {
					SpellEngine.error("Spell '" + id + "' creates the spell '" + name + "' from its template, but a spell of that name is"
						+ " already written: the written one is kept.");
					continue;
				}
				spells.set(name, null);
				spells.createSection(name, spellCreated.body());

				// Options nothing reads in the template are reported, like those of other spells.
				String templateSpell = spellCreated.templateSpell();
				Template template = spellCreated.template();
				if (!templateSpell.contains("."))
					usage.map("spells." + name, template.file(), SECTION + "." + template.name() + ".spells." + templateSpell);
			}
		}
	}

	/**
	 * Fills in the template of {@code spell}, named {@code id}, into {@code created}. A created spell that uses
	 * a template is filled in too.
	 */
	private void instantiate(String id, Map<String, Object> spell, Deque<String> stack, Map<String, Created> created) throws TemplateException {
		String templateName = String.valueOf(spell.get(TEMPLATE_KEY));
		Template template = templates.get(templateName);
		if (template == null) throw new TemplateException("unknown template '" + templateName + "'.");
		if (stack.contains(templateName))
			throw new TemplateException("template '" + templateName + "' uses itself (" + String.join(" -> ", stack) + " -> " + templateName + ").");

		Map<String, Object> params = new LinkedHashMap<>(template.params());
		Object preset = spell.get(PRESET_KEY);
		if (preset != null) {
			if (!(template.presets().get(String.valueOf(preset)) instanceof Map<?, ?> values))
				throw new TemplateException("template '" + templateName + "' has no preset '" + preset + "'.");
			values.forEach((key, value) -> params.put(String.valueOf(key), value));
		}
		Object given = spell.get(PARAMS_KEY);
		if (given != null && !(given instanceof Map<?, ?>)) throw new TemplateException("'" + PARAMS_KEY + "' must be a section.");
		if (given instanceof Map<?, ?> map) map.forEach((key, value) -> params.put(String.valueOf(key), value));
		params.put("id", id);

		stack.push(templateName);
		try {
			for (Map.Entry<String, Object> entry : template.spells().entrySet()) {
				String name = String.valueOf(fill(entry.getKey(), params, templateName));
				if (!(entry.getValue() instanceof Map<?, ?>))
					throw new TemplateException("spell '" + entry.getKey() + "' of template '" + templateName + "' must be a section.");

				@SuppressWarnings("unchecked")
				Map<String, Object> body = (Map<String, Object>) fill(entry.getValue(), params, templateName);
				if (entry.getKey().equals(MAIN_SPELL)) {
					Map<String, Object> overrides = new LinkedHashMap<>(spell);
					overrides.remove(TEMPLATE_KEY);
					overrides.remove(PARAMS_KEY);
					overrides.remove(PRESET_KEY);
					merge(body, overrides);
				}

				if (body.get(TEMPLATE_KEY) instanceof String) {
					if (name.equals(id)) throw new TemplateException("the \"" + MAIN_SPELL + "\" spell of template '" + templateName + "' cannot use a template.");
					instantiate(name, body, stack, created);
					continue;
				}

				if (created.containsKey(name)) throw new TemplateException("template '" + templateName + "' creates the spell '" + name + "' twice.");
				created.put(name, new Created(body, template, entry.getKey()));
			}
		} finally {
			stack.pop();
		}
	}

	/**
	 * A copy of {@code value} with its parameters filled in.
	 */
	private static Object fill(Object value, Map<String, Object> params, String template) throws TemplateException {
		if (value instanceof String text) {
			Matcher whole = PARAMETER.matcher(text);
			if (whole.matches()) return copy(parameter(whole.group(1), params, template));

			Matcher matcher = PARAMETER.matcher(text);
			StringBuilder out = new StringBuilder();
			while (matcher.find()) {
				Object parameter = parameter(matcher.group(1), params, template);
				if (parameter instanceof Map<?, ?> || parameter instanceof List<?>)
					throw new TemplateException("parameter '" + matcher.group(1) + "' of template '" + template + "' is a list or a section, it cannot go inside a text: \"" + text + "\".");
				matcher.appendReplacement(out, Matcher.quoteReplacement(String.valueOf(parameter)));
			}
			matcher.appendTail(out);
			return out.toString();
		}

		if (value instanceof Map<?, ?> map) {
			Map<String, Object> out = new LinkedHashMap<>();
			for (Map.Entry<?, ?> entry : map.entrySet())
				out.put(String.valueOf(fill(String.valueOf(entry.getKey()), params, template)), fill(entry.getValue(), params, template));
			return out;
		}

		if (value instanceof List<?> list) {
			List<Object> out = new ArrayList<>();
			for (Object element : list) {
				if (element instanceof String text) {
					Matcher whole = PARAMETER.matcher(text);
					if (whole.matches() && parameter(whole.group(1), params, template) instanceof List<?> values) {
						for (Object v : values) out.add(copy(v));
						continue;
					}
				}
				out.add(fill(element, params, template));
			}
			return out;
		}

		return value;
	}

	private static Object parameter(String name, Map<String, Object> params, String template) throws TemplateException {
		if (!params.containsKey(name)) throw new TemplateException("template '" + template + "' needs the parameter '" + name + "', which has no value.");
		return params.get(name);
	}

	/**
	 * Writes {@code overrides} over {@code base}: sections are merged key by key, any other value replaces.
	 */
	@SuppressWarnings("unchecked")
	private static void merge(Map<String, Object> base, Map<String, Object> overrides) {
		for (Map.Entry<String, Object> entry : overrides.entrySet()) {
			Object old = base.get(entry.getKey());
			if (old instanceof Map<?, ?> oldMap && entry.getValue() instanceof Map<?, ?> newMap) {
				Map<String, Object> merged = new LinkedHashMap<>((Map<String, Object>) oldMap);
				merge(merged, (Map<String, Object>) newMap);
				base.put(entry.getKey(), merged);
			} else base.put(entry.getKey(), copy(entry.getValue()));
		}
	}

	private static Object copy(Object value) {
		if (value instanceof ConfigurationSection section) return toMap(section);
		if (value instanceof Map<?, ?> map) {
			Map<String, Object> out = new LinkedHashMap<>();
			map.forEach((key, v) -> out.put(String.valueOf(key), copy(v)));
			return out;
		}
		if (value instanceof List<?> list) {
			List<Object> out = new ArrayList<>();
			for (Object v : list) out.add(copy(v));
			return out;
		}
		return value;
	}

	/**
	 * A section as nested maps. Listing the keys says nothing about the options in use: the caller pauses the tracking.
	 */
	private static Map<String, Object> toMap(ConfigurationSection section) {
		Map<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<String, Object> entry : section.getValues(false).entrySet()) out.put(entry.getKey(), copy(entry.getValue()));
		return out;
	}

}
