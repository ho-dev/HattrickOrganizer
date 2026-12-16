package module.playeroverview

import core.gui.comp.table.PlayerModel
import core.gui.model.UserColumnController
import core.model.HOVerwaltung

class NationalProspectPlayerOverviewTableModel(id: UserColumnController.ColumnModelId, name: String) :
    PlayerOverviewTableModel(id, name) {

    init {
        this.protectedPlayerModel = PlayerModel({ HOVerwaltung.instance().model.nationalProspectPlayers })
    }
}
