package me.afterchange.spellengine.teams;

/**
 * How two entities stand towards each other.
 */
public enum Relation {

	/** At least one of them is not in a team (mobs never are): no rule applies. */
	NONE,

	/** Both are in the same team. */
	TEAMMATE,

	/** Their teams are allied: one of them lists the other in its allies. */
	ALLY,

	/** Both are in teams that are not allied. */
	ENEMY

}
