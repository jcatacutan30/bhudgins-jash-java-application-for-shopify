package jash;

import java.nio.file.Path;
import java.nio.file.Paths;

import javax.swing.UIManager;

import org.apache.commons.lang3.SystemUtils;

import hudgins.bobby.data.BProp;
import hudgins.bobby.logging.JLog;
import jash.helpers.Helper;
import jash.ui.MainUI;

public class Jash extends Helper {
	
	public static void main(String[] args) {

		try {
			
			Path configPath = Paths.get(args[0], "config.properties");
			BProp.loadProperties(configPath);
			
		} catch (Exception exc) {
			
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
		
		if (SystemUtils.IS_OS_WINDOWS) {
			try {
				
				// UIManager.setLookAndFeel("com.jgoodies.looks.plastic.PlasticLookAndFeel");
				
			} catch (Exception exc) {
				JLog.printStackTrace(exc);
			}
		}
		
		MainUI ui = new MainUI();
		ui.setVisible(true);;
	}
}
