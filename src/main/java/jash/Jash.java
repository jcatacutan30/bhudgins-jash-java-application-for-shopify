package jash;

import java.nio.file.Path;
import java.nio.file.Paths;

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
		
		MainUI ui = new MainUI();
		ui.setVisible(true);;
	}
}
