package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.audio.SoundSynthesizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class GroceryKind(
  val displayName: String,
  val accentColor: Color,
) {
  APPLE("Manzana", Color(0xFFE53935)),
  BREAD("Pan", Color(0xFFD98A2B)),
  MILK("Leche", Color(0xFF2196F3)),
  CHEESE("Queso", Color(0xFFFBC02D)),
  BANANA("Banana", Color(0xFFF5B400)),
  CARROT("Zanahoria", Color(0xFFF4511E)),
}

data class GroceryItem(
  val id: Long,
  val kind: GroceryKind,
  val isNeeded: Boolean,
  val inBasket: Boolean = false,
)

data class SupermarketUiState(
  val phase: GamePhase = GamePhase.PLAYING,
  val levelNumber: Int = 1,
  val score: Int = 0,
  val items: List<GroceryItem> = emptyList(),
  val motivationalMessage: String = "Arrastra los productos dentro de la cesta",
  val isHintMessage: Boolean = false,
) {
  val neededCount: Int
    get() = items.count { it.isNeeded }
  val collectedCount: Int
    get() = items.count { it.isNeeded && it.inBasket }
  val collectedItems: List<GroceryItem>
    get() = items.filter { it.inBasket }
}

class SupermarketController(
  private val sound: SoundSynthesizer,
) {
  private val _uiState = MutableStateFlow(SupermarketUiState())
  val uiState: StateFlow<SupermarketUiState> = _uiState.asStateFlow()

  private var nextId = 1L
  private var praiseIdx = 0

  private val praises =
    listOf(
      "¡Muy bien! Guardado en la cesta",
      "¡Excelente pulso!",
      "¡Perfecto, directo a la cesta!",
      "¡Lo estás haciendo genial!",
    )

  fun startLevel(levelNumber: Int = 1, resetScore: Boolean = true) {
    val allKinds = GroceryKind.entries
    val items =
      when (levelNumber) {
        1 -> {
          // Level 1: 3 items, all 3 needed (pure drag-and-drop practice)
          listOf(GroceryKind.APPLE, GroceryKind.BREAD, GroceryKind.MILK).map { kind ->
            GroceryItem(id = nextId++, kind = kind, isNeeded = true)
          }
        }
        2 -> {
          // Level 2: 4 items on shelf, 3 needed
          val neededSet = setOf(GroceryKind.CHEESE, GroceryKind.APPLE, GroceryKind.CARROT)
          listOf(GroceryKind.APPLE, GroceryKind.BREAD, GroceryKind.CHEESE, GroceryKind.CARROT).map { kind ->
            GroceryItem(id = nextId++, kind = kind, isNeeded = kind in neededSet)
          }
        }
        else -> {
          // Level 3: 6 items on shelf, 4 needed
          val neededSet =
            setOf(GroceryKind.MILK, GroceryKind.BANANA, GroceryKind.BREAD, GroceryKind.CARROT)
          allKinds.map { kind ->
            GroceryItem(id = nextId++, kind = kind, isNeeded = kind in neededSet)
          }
        }
      }

    val startMsg =
      if (levelNumber == 1) "Arrastra cada producto hasta dentro de la cesta"
      else "Arrastra a la cesta los productos con estrella"

    _uiState.update { prev ->
      SupermarketUiState(
        phase = GamePhase.PLAYING,
        levelNumber = levelNumber,
        score = if (resetScore) 0 else prev.score,
        items = items,
        motivationalMessage = startMsg,
        isHintMessage = false,
      )
    }
  }

  fun togglePause() {
    _uiState.update { s ->
      when (s.phase) {
        GamePhase.PLAYING -> s.copy(phase = GamePhase.PAUSED)
        GamePhase.PAUSED -> s.copy(phase = GamePhase.PLAYING)
        else -> s
      }
    }
  }

  fun restartCurrentLevel() {
    val lvl = _uiState.value.levelNumber
    startLevel(lvl, resetScore = (lvl == 1))
  }

  fun nextLevel() {
    val next = _uiState.value.levelNumber + 1
    if (next <= 3) {
      startLevel(next, resetScore = false)
    } else {
      startLevel(1, resetScore = true)
    }
  }

  fun onItemDroppedInBasket(itemId: Long) {
    val current = _uiState.value
    if (current.phase != GamePhase.PLAYING) return

    val target = current.items.firstOrNull { it.id == itemId } ?: return
    if (target.inBasket) return

    if (!target.isNeeded) {
      sound.playGentleMiss()
      _uiState.update {
        it.copy(
          motivationalMessage = "${target.kind.displayName} no está en la lista. Busca los de estrella",
          isHintMessage = true,
        )
      }
      return
    }

    val updatedItems =
      current.items.map { item ->
        if (item.id == itemId) item.copy(inBasket = true) else item
      }
    val allCollected = updatedItems.filter { it.isNeeded }.all { it.inBasket }
    val nextPhase =
      if (!allCollected) {
        GamePhase.PLAYING
      } else if (current.levelNumber < 3) {
        GamePhase.LEVEL_COMPLETE
      } else {
        GamePhase.VICTORY
      }

    if (allCollected) {
      if (nextPhase == GamePhase.VICTORY) sound.playVictory() else sound.playObjectiveComplete()
    } else {
      sound.playBasketDrop()
    }

    val msg =
      if (allCollected) "¡Cesta completa! ¡Excelente trabajo!"
      else "${praises[praiseIdx++ % praises.size]} (${target.kind.displayName})"

    _uiState.update {
      current.copy(
        phase = nextPhase,
        score = current.score + 25,
        items = updatedItems,
        motivationalMessage = msg,
        isHintMessage = false,
      )
    }
  }

  fun onItemDroppedOutside() {
    val current = _uiState.value
    if (current.phase != GamePhase.PLAYING) return
    sound.playGentleMiss()
    _uiState.update {
      it.copy(
        motivationalMessage = "Arrastra el producto hasta dentro de la cesta",
        isHintMessage = true,
      )
    }
  }
}
