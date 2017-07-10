package jash.ui.helpers;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Listeners implements ActionListener{

	@Override
	public void actionPerformed(ActionEvent e) {
		
		switch (e.getActionCommand()) {
		
		case "process":
			
			break;
			
		case "processChange":
			
			break;
			
		case "brandChange":
			
			break;
		}
	}

	public static void setListeners() {
		
		Listeners listeners = new Listeners();
	}
}
