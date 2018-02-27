package jash.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import hudgins.bobby.UI.AbstractMainUi;
import jash.ui.containers.BottomPanel;
import jash.ui.containers.ControlPanel;
import jash.ui.containers.LogPanel;
import jash.ui.containers.PanelManager;

@SuppressWarnings("serial")
public class MainUI extends AbstractMainUi{

	public MainUI() {
		
		setTitle("ShopMan");
		setLayout(new BorderLayout());
		setMinimumSize(new Dimension(1000, 650));
		
		new LogPanel(this);
		new BottomPanel(this);
		new ControlPanel(this);

		PanelManager.change(PanelManager.PANEL_LISTING);
	}
}
