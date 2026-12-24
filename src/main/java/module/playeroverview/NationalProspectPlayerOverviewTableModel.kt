package module.playeroverview

import core.db.DBManager
import core.gui.comp.table.PlayerModel
import core.gui.model.UserColumnController
import core.model.HOVerwaltung
import core.model.player.Player

class NationalProspectPlayerOverviewTableModel(id: UserColumnController.ColumnModelId, name: String) :
    PlayerOverviewTableModel(id, name) {

    init {
        this.protectedPlayerModel = PlayerModel({ HOVerwaltung.instance().model.nationalProspectPlayers })
    }

    override fun loadPlayers(hrfId: Int): MutableList<Player> {
        return DBManager.instance().loadPlayers(hrfId, true)
    }
}
