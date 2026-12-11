package com.example.model

object SampleProjects {

    fun createEditableExampleProject(userId: String): GameProject {
        val heroId = "hero_cubo"
        val groundId = "ground_floor"
        val plat1Id = "plat_1"
        val plat2Id = "plat_2"
        val platGoalId = "plat_goal"
        val coin1Id = "coin_1"
        val coin2Id = "coin_2"
        val spikeId = "spike_1"
        val orbId = "orb_patrol"
        val goalId = "goal_star"

        val objects = listOf(
            GameObject(
                id = groundId,
                name = "Suelo",
                tag = GameTag.GROUND,
                shape = ShapeType.PLATFORM,
                sprite = SpriteType.GRASS_BLOCK,
                colorHex = "#10B981",
                x = 0f,
                y = 540f,
                width = 1000f,
                height = 60f,
                zOrder = -1,
                useGravity = false,
                solid = true,
                rules = emptyList()
            ),
            GameObject(
                id = plat1Id,
                name = "Plataforma 1",
                shape = ShapeType.PLATFORM,
                sprite = SpriteType.BRICK_WALL,
                colorHex = "#06B6D4",
                x = 220f,
                y = 420f,
                width = 200f,
                height = 28f,
                useGravity = false,
                solid = true,
                rules = emptyList()
            ),
            GameObject(
                id = plat2Id,
                name = "Plataforma 2",
                shape = ShapeType.PLATFORM,
                sprite = SpriteType.BRICK_WALL,
                colorHex = "#06B6D4",
                x = 500f,
                y = 310f,
                width = 210f,
                height = 28f,
                useGravity = false,
                solid = true,
                rules = emptyList()
            ),
            GameObject(
                id = platGoalId,
                name = "Plataforma Meta",
                shape = ShapeType.PLATFORM,
                sprite = SpriteType.GRASS_BLOCK,
                colorHex = "#10B981",
                x = 760f,
                y = 210f,
                width = 200f,
                height = 28f,
                useGravity = false,
                solid = true,
                rules = emptyList()
            ),
            GameObject(
                id = coin1Id,
                name = "Moneda 1",
                tag = GameTag.COIN,
                shape = ShapeType.STAR,
                sprite = SpriteType.COIN,
                colorHex = "#F59E0B",
                x = 298f,
                y = 356f,
                width = 44f,
                height = 44f,
                angularSpeed = 45f,
                zOrder = 1,
                useGravity = false,
                solid = false,
                rules = listOf(
                    BlockRule(
                        id = "r_c1_destroy",
                        triggerType = TriggerType.ON_COLLIDE,
                        triggerParam = heroId,
                        actionType = ActionType.DESTROY,
                        actionParam = DestroyTarget.SELF.name
                    ),
                    BlockRule(
                        id = "r_c1_fx",
                        triggerType = TriggerType.ON_COLLIDE,
                        triggerParam = heroId,
                        actionType = ActionType.SPAWN_PARTICLES,
                        actionParam = ParticlePreset.SPARKS.name
                    )
                )
            ),
            GameObject(
                id = coin2Id,
                name = "Moneda 2",
                tag = GameTag.COIN,
                shape = ShapeType.STAR,
                sprite = SpriteType.COIN,
                colorHex = "#F59E0B",
                x = 582f,
                y = 246f,
                width = 44f,
                height = 44f,
                angularSpeed = 45f,
                zOrder = 1,
                useGravity = false,
                solid = false,
                rules = listOf(
                    BlockRule(
                        id = "r_c2_destroy",
                        triggerType = TriggerType.ON_COLLIDE,
                        triggerParam = heroId,
                        actionType = ActionType.DESTROY,
                        actionParam = DestroyTarget.SELF.name
                    ),
                    BlockRule(
                        id = "r_c2_fx",
                        triggerType = TriggerType.ON_COLLIDE,
                        triggerParam = heroId,
                        actionType = ActionType.SPAWN_PARTICLES,
                        actionParam = ParticlePreset.SPARKS.name
                    )
                )
            ),
            GameObject(
                id = spikeId,
                name = "Pincho",
                tag = GameTag.HAZARD,
                shape = ShapeType.TRIANGLE,
                sprite = SpriteType.SPIKES,
                colorHex = "#F43F5E",
                x = 450f,
                y = 492f,
                width = 48f,
                height = 48f,
                useGravity = false,
                solid = false,
                rules = emptyList()
            ),
            GameObject(
                id = orbId,
                name = "Orbe",
                tag = GameTag.ENEMY,
                shape = ShapeType.CIRCLE,
                sprite = SpriteType.SLIME,
                colorHex = "#8B5CF6",
                x = 840f,
                y = 484f,
                width = 44f,
                height = 44f,
                zOrder = 1,
                useGravity = false,
                solid = false,
                rules = listOf(
                    BlockRule(
                        id = "r_orb_patrol",
                        triggerType = TriggerType.ON_START,
                        triggerParam = "",
                        actionType = ActionType.MOVE,
                        actionParam = "${MoveDirection.LEFT.name}:${MoveSpeed.SLOW.name}"
                    )
                )
            ),
            GameObject(
                id = goalId,
                name = "Meta",
                tag = GameTag.GOAL,
                shape = ShapeType.STAR,
                sprite = SpriteType.FLAG,
                colorHex = "#10B981",
                x = 832f,
                y = 140f,
                width = 58f,
                height = 58f,
                zOrder = 1,
                useGravity = false,
                solid = false,
                rules = emptyList()
            ),
            GameObject(
                id = heroId,
                name = "Héroe",
                tag = GameTag.PLAYER,
                shape = ShapeType.SQUARE,
                sprite = SpriteType.HERO_BOT,
                colorHex = "#FF5A36",
                x = 70f,
                y = 460f,
                width = 56f,
                height = 56f,
                zOrder = 2,
                useGravity = true,
                solid = true,
                isCameraTarget = true,
                rules = listOf(
                    BlockRule(
                        id = "r_h_left",
                        triggerType = TriggerType.ON_BUTTON,
                        triggerParam = GameButton.LEFT.name,
                        actionType = ActionType.MOVE,
                        actionParam = "${MoveDirection.LEFT.name}:${MoveSpeed.NORMAL.name}"
                    ),
                    BlockRule(
                        id = "r_h_right",
                        triggerType = TriggerType.ON_BUTTON,
                        triggerParam = GameButton.RIGHT.name,
                        actionType = ActionType.MOVE,
                        actionParam = "${MoveDirection.RIGHT.name}:${MoveSpeed.NORMAL.name}"
                    ),
                    BlockRule(
                        id = "r_h_jump",
                        triggerType = TriggerType.ON_BUTTON,
                        triggerParam = GameButton.JUMP.name,
                        actionType = ActionType.JUMP,
                        actionParam = JumpPower.HIGH.name
                    ),
                    BlockRule(
                        id = "r_h_c1",
                        triggerType = TriggerType.ON_COLLIDE,
                        triggerParam = coin1Id,
                        actionType = ActionType.ADD_SCORE,
                        actionParam = "10"
                    ),
                    BlockRule(
                        id = "r_h_c2",
                        triggerType = TriggerType.ON_COLLIDE,
                        triggerParam = coin2Id,
                        actionType = ActionType.ADD_SCORE,
                        actionParam = "10"
                    ),
                    BlockRule(
                        id = "r_h_spike",
                        triggerType = TriggerType.ON_COLLIDE,
                        triggerParam = spikeId,
                        actionType = ActionType.RESTART,
                        actionParam = ""
                    ),
                    BlockRule(
                        id = "r_h_orb",
                        triggerType = TriggerType.ON_COLLIDE,
                        triggerParam = orbId,
                        actionType = ActionType.RESTART,
                        actionParam = ""
                    ),
                    BlockRule(
                        id = "r_h_goal",
                        triggerType = TriggerType.ON_COLLIDE,
                        triggerParam = goalId,
                        actionType = ActionType.WIN,
                        actionParam = ""
                    )
                )
            )
        )

        return GameProject(
            userId = userId,
            title = "Aventura del Cubo",
            description = "Juego de ejemplo editable: salta plataformas, recoge estrellas y llega a la meta.",
            backgroundColorHex = "#13152A",
            gravityEnabled = true,
            gravityStrength = 1.0,
            exampleTemplate = true,
            objects = objects.map { it.toMap() }
        )
    }

    fun createBlankProject(userId: String, title: String): GameProject {
        val ground = GameObject(
            id = "ground_1",
            name = "Suelo",
            shape = ShapeType.PLATFORM,
            colorHex = "#334155",
            x = 0f,
            y = 540f,
            width = 1000f,
            height = 60f,
            useGravity = false,
            solid = true,
            rules = emptyList()
        )
        val player = GameObject(
            id = "player_1",
            name = "Jugador",
            shape = ShapeType.SQUARE,
            colorHex = "#FF5A36",
            x = 120f,
            y = 450f,
            width = 58f,
            height = 58f,
            useGravity = true,
            solid = true,
            rules = listOf(
                BlockRule(
                    id = "r_p_right",
                    triggerType = TriggerType.ON_BUTTON,
                    triggerParam = GameButton.RIGHT.name,
                    actionType = ActionType.MOVE,
                    actionParam = "${MoveDirection.RIGHT.name}:${MoveSpeed.NORMAL.name}"
                ),
                BlockRule(
                    id = "r_p_left",
                    triggerType = TriggerType.ON_BUTTON,
                    triggerParam = GameButton.LEFT.name,
                    actionType = ActionType.MOVE,
                    actionParam = "${MoveDirection.LEFT.name}:${MoveSpeed.NORMAL.name}"
                ),
                BlockRule(
                    id = "r_p_jump",
                    triggerType = TriggerType.ON_BUTTON,
                    triggerParam = GameButton.JUMP.name,
                    actionType = ActionType.JUMP,
                    actionParam = JumpPower.HIGH.name
                )
            )
        )

        return GameProject(
            userId = userId,
            title = title.trim().ifBlank { "Mi juego 2D" },
            description = "Escena 2D personalizada con bloques visuales.",
            backgroundColorHex = "#13152A",
            gravityEnabled = true,
            gravityStrength = 1.0,
            exampleTemplate = false,
            objects = listOf(ground.toMap(), player.toMap())
        )
    }
}
