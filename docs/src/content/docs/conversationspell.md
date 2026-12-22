---
title: "ConversationSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/ConversationSpell.java)

```yml
spell-class: ".targeted.ConversationSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

Asks the target a question in chat and stores their answer in a variable. This is a targeted spell, so remember to use `target-self: true` to capture the caster's response instead.

While the player has a question to answer, their next chat message is the answer: it is not sent to the chat. An answer that is not valid for the prompt asks the question again. A player asked several questions answers them in order. The question ends when the player quits.



## Configuration:

| Option | Description |
|:-------|:------------|
| `conversation` | Starts a section with a number of options. Will fail if not defined. |


### Conversation Options:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `prefix` | Text put before the question and the echoed answer. | String |  |
| `local-echo` | Whether or not to let the player see their responses in chat. | Boolean | `true` |
| `timeout-seconds` | Seconds without an answer before the question ends. Each invalid answer restarts the timer. `0` for no timeout. | Integer | `30` |
| `escape-sequence` | The exact message (**in quotes**) the player can send to end the question without answering. | String |  |
| `first-prompt` | Name is misleading - you can only have one prompt. Starts a section with several options. It will fail if not defined. | [Prompt Options](#prompt-options) |  |


### Prompt Options:

| Option | Description |
|:-------|:------------|
| `prompt-type` | Accepts the values `regex`, `fixed-set`, or `enum`. |
| `prompt-text` | The question, sent to the player when the spell is cast and again after an invalid answer. Supports [Rich Text](/SpellEngine/expression/#rich-text) and variable placeholders. |
| `variable-name` | The variable to save the response to. |

Expand that same section with the prompt type's specific options. For:
- `regex` - add `regexp` option which accepts a valid RegExp string. To capture any chat message, set this to `.*`
- `fixed-set` - add an `options` string list for valid expected responses (case sensitive).
- `enum` - add `enum-class` string with the fully qualified class name of a Java enum. Valid responses are the names of its constants, in upper case. For example, `org.bukkit.GameMode` accepts `SURVIVAL`, `CREATIVE`, `ADVENTURE` and `SPECTATOR`. Classes that are not enums, such as `org.bukkit.potion.PotionEffectType`, are refused when the spell loads.



## Example:

```yml
variables:
    response:
        type: playerstring

Conversation:
    spell-class: ".targeted.ConversationSpell"
    target-self: true
    conversation:
        prefix: "&3&l[&bQuest&3&l] &7"
        local-echo: true
        first-prompt:
            prompt-type: fixed-set
            prompt-text: |
                Are you a magic user? Can you help me?
                &3Do you want to accept this quest? §bType your response!
                &7- &aYes
                &7- &cNo
            options:
                - "Yes"
                - "No"
            variable-name: response
        timeout-seconds: 6
        escape-sequence: "Exit"
```
The example below shows a way to cast a spell to utilise the response as soon as one is captured.
```yml
variables:
    response:
        type: playerstring

await_response:
    spell-class: ".MultiSpell"
    variable-mods-cast: [response =unset]
    spells: [conversation, conversation_loop]

conversation:
    spell-class: ".targeted.ConversationSpell"
    helper-spell: true
    target-self: true
    conversation:
        local-echo: false
        timeout-seconds: 10
        escape-sequence: "Exit"
        first-prompt:
            prompt-type: regex
            prompt-text: "&3Enter password:"
            regexp: ".*"
            variable-name: response

conversation_loop:
    spell-class: ".targeted.LoopSpell"
    helper-spell: true
    duration: 10 * 20
    interval: 10
    targeted: false
    cancel-on-death: true
    spells: [check_response]

check_response:
    spell-class: ".MultiSpell"
    helper-spell: true
    modifiers: [variablestringequals response=unset deny]
    spells: [report_response(mode=full), stop_loop]

stop_loop:
    spell-class: ".targeted.CleanseSpell"
    helper-spell: true
    target-self: true
    remove: ["loop:conversation_loop"]

report_response:
    spell-class: ".instant.DummySpell"
    helper-spell: true
    str-cast-self: "%var:response%"
```
