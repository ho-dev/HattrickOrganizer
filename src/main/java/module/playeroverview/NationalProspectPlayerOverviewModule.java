package module.playeroverview;

import core.gui.model.UserColumnController;
import core.module.DefaultModule;

import javax.swing.*;
import java.awt.event.KeyEvent;

public final class NationalProspectPlayerOverviewModule extends DefaultModule {

    private PlayerOverviewPanel overviewPanel;

    public NationalProspectPlayerOverviewModule() {
        super(true);
    }

    @Override
    public int getModuleId() {
        return NATIONAL_PROSPECT_PLAYERS;
    }

    @Override
    public String getTranslationKey() {
        return "NationalProspectPlayerOverview";
    }

    @Override
    public JPanel createTabPanel() {
        overviewPanel = new PlayerOverviewPanel(UserColumnController.instance().getNTProspectPlayerOverviewModel());
        return overviewPanel;
    }

    @Override
    public void storeUserSettings() {
        if (overviewPanel != null) {
            overviewPanel.storeUserSettings();
        }
    }

    public KeyStroke getKeyStroke() {
        return KeyStroke.getKeyStroke(KeyEvent.VK_4, KeyEvent.CTRL_DOWN_MASK);
    }
}
