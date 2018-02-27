package jash;

import java.io.IOException;

import jash.helpers.Helper;
import jash.ui.MainUI;

public class Jash extends Helper {
	
	public static void main(String[] args) {
		
		try {

			loadProperties();
		
		} catch (IOException e) {
			
			exit(e);
		}
		
		MainUI ui = new MainUI();
		ui.setVisible(true);;
	}
}
