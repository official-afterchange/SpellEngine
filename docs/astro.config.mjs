// @ts-check
import { defineConfig } from 'astro/config';
import starlight from '@astrojs/starlight';
import starlightLinksValidator from 'starlight-links-validator';
import starlightThemeRapide from 'starlight-theme-rapide';

// The documentation of SpellEngine, published on GitHub Pages by .github/workflows/docs.yml.
export default defineConfig({
	site: 'https://official-afterchange.github.io',
	base: '/SpellEngine',
	trailingSlash: 'always',
	integrations: [
		starlight({
			title: 'SpellEngine',
			logo: { src: './src/assets/spellengine.svg', alt: 'SpellEngine logo' },
			// favicon.svg (Starlight's default) is the small-size cut of the logo; the others are for older browsers and iOS.
			head: [
				{ tag: 'link', attrs: { rel: 'icon', href: '/SpellEngine/favicon.ico', sizes: '48x48' } },
				{ tag: 'link', attrs: { rel: 'apple-touch-icon', href: '/SpellEngine/apple-touch-icon.png' } },
				{ tag: 'meta', attrs: { name: 'theme-color', content: '#735cc7' } },
			],
			description: 'Create spells, mechanics and effects for Paper servers, with YAML only.',
			social: [{ icon: 'github', label: 'GitHub', href: 'https://github.com/official-afterchange/SpellEngine' }],
			editLink: { baseUrl: 'https://github.com/official-afterchange/SpellEngine/edit/main/docs/' },
			lastUpdated: true,
			// Our colors on top of the Rapide theme.
			customCss: ['./src/styles/custom.css'],
			plugins: [
				starlightThemeRapide(),
				// Fails the build on a link to a page or heading that does not exist.
				starlightLinksValidator(),
			],
			sidebar: [
			{
				label: "General Links",
				items: [
					{ label: "Main Page", link: '/' },
					{ label: "Getting Started", slug: "getting-started" },
					{ label: "YAML Guide", slug: "yaml-guide" },
					{ label: "General Configuration", slug: "general-configuration" },
					{ label: "Mana Configuration", slug: "mana-configuration" },
					{ label: "Commands", slug: "commands" },
					{ label: "Permissions", slug: "permissions" },
					{ label: "Placeholders", slug: "placeholders" },
				],
			},
			{
				label: "Spell Configuration",
				items: [
					{ label: "Spell Configuration", slug: "spell-configuration" },
					{ label: "No Magic Zones", slug: "no-magic-zones" },
					{ label: "Spell List", slug: "spell-list" },
					{ label: "Spell Chaining", slug: "spell-chaining" },
					{ label: "Spell Templates", slug: "spell-templates" },
					{ label: "Cast Arguments (mode, delay, etc.)", slug: "cast-arguments" },
					{ label: "Modifiers", slug: "modifiers" },
					{ label: "Spell Effects", slug: "spell-effects" },
					{
						label: "Variables",
						items: [
							{ label: "Overview", slug: "variables" },
							{ label: "Variable Modification", slug: "variable-modification" },
							{ label: "Meta Variables", slug: "meta-variables" },
						],
					},
					{ label: "Magic Items", slug: "magic-items" },
					{ label: "Custom Recipes", slug: "custom-recipes" },
					{ label: "Entity Data", slug: "entity-data" },
				],
			},
			{
				label: "Addons",
				items: [
					{ label: "Teams Addon", slug: "teams-addon" },
					{ label: "WorldGuard Addon", slug: "worldguard-addon" },
					{ label: "Skript Addon", slug: "skript-addon" },
				],
			},
			{
				label: "Useful Links",
				items: [
					{ label: "Plugin Releases", link: "https://github.com/official-afterchange/SpellEngine/releases" },
					{ label: "Frequently Asked Questions", slug: "faq" },
					{ label: "Dev API", slug: "dev-api" },
					{ label: "Source Code", link: "https://github.com/official-afterchange/SpellEngine" },
					{ label: "Resources", slug: "resources" },
				],
			},
			],
		}),
	],
});
