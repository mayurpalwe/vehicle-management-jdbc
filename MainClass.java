package com.tka.jdbc_6;

import com.tka.jdbc_6.daoimpl.DatabaseOperation;

public class MainClass {
	public static void main(String[] args) {
		DatabaseOperation db = new DatabaseOperation();
		db.showMenu();
	}
}