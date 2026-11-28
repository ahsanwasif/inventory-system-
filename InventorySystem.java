

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.Vector;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import com.formdev.flatlaf.*;

class InventorySystem {
    private Vector<Item> items;
    private final String url = "jdbc:sqlite:inventory.db";
    private JTable inventoryTable;

    public InventorySystem() {
        items = new Vector<>();
        createTables();
        loadItemsFromDatabase();
    }
    public Vector<String> getnames(){
    	Vector<String> columnNames = new Vector<>();
        columnNames.add("ID");
        columnNames.add("Name");
        columnNames.add("Cost");
        columnNames.add("Expiry");
        columnNames.add("Quantity");
        
        return columnNames;
    }
    public void createTables() {
        String inventoryQuery = "CREATE TABLE IF NOT EXISTS inventory (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "cost INTEGER NOT NULL, " +
                "expiry DATE NOT NULL, " +
                "quantity INTEGER NOT NULL)";
        String salesQuery = "CREATE TABLE IF NOT EXISTS sales (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "quantity INTEGER NOT NULL, " +
                "sale_price INTEGER NOT NULL, " +
                "sale_date DATE NOT NULL)";
        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {
            stmt.execute(inventoryQuery);
            stmt.execute(salesQuery);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public void loadItemsFromDatabase() {
        items.clear();
        String query = "SELECT * FROM inventory";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                int cost = rs.getInt("cost");
                Date expiry = rs.getDate("expiry");
                int quantity = rs.getInt("quantity");
                items.add(new Item(id, name, cost, expiry, quantity));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public void displayGUI() {
        JFrame frame = new JFrame("Inventory Management System");
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        
        JPanel searchPanel = new JPanel(new FlowLayout());
        JLabel nameLabel = new JLabel("Name:");
        JTextField nameField = new JTextField(10);
        JLabel priceLabel = new JLabel("Max Price:");
        JTextField priceField = new JTextField(10);
        JButton searchButton = new JButton("Search");

        searchPanel.add(nameLabel);
        searchPanel.add(nameField);
        searchPanel.add(priceLabel);
        searchPanel.add(priceField);
        searchPanel.add(searchButton);
        frame.add(searchPanel, BorderLayout.NORTH);
      
        DefaultTableModel tableModel = new DefaultTableModel(loadTableData(),getnames());
        inventoryTable = new JTable(tableModel);
        JScrollPane tableScrollPane = new JScrollPane(inventoryTable);
        
        searchButton.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				// TODO Auto-generated method stub
				Vector<Vector<Object>> searchlist=new Vector<>();
				String name=nameField.getText();
				for(Item item:items) {
					if(item.getName().contains(name)) {
						Vector<Object> row = new Vector<>();
						row.add(item.getId());
						row.add(item.getName());
						row.add(item.getCost());
						row.add(item.getExpiry());
						row.add(item.getQuantity());
						searchlist.add(row);
					}
				}
				JFrame f=new JFrame();
				f.setSize(300,300);
				f.setLayout(new BorderLayout());
				f.setVisible(true);
				JTable table=new JTable(searchlist,getnames());
				f.add(table,BorderLayout.CENTER);
				//DefaultTableModel tableModel = new DefaultTableModel(loadTableData(),getnames());
		        //inventoryTable = new JTable(new DefaultTableModel(searchlist,getnames()));
				//tableModel.setDataVector(searchlist, getnames());
				
			}
        	
        });

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addItemButton = new JButton("Add Item");
        JButton recordSaleButton = new JButton("Record Sale");
        JButton viewSalesButton = new JButton("View Sales");
        JButton billingButton = new JButton("Billing");
        JButton updateItem=new JButton("Update");
        JButton deleteitem=new JButton("delete");
        buttonPanel.add(addItemButton);
        buttonPanel.add(recordSaleButton);
        buttonPanel.add(viewSalesButton);
        buttonPanel.add(billingButton);
        buttonPanel.add(deleteitem);
        buttonPanel.add(updateItem);

        
        updateItem.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				// TODO Auto-generated method stub
				openUpdateItemDialog(tableModel);
			}
        	
        });
        
        deleteitem.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				// TODO Auto-generated method stub
				 openDeleteItemDialog(tableModel);
			}
        	
        });
        
        addItemButton.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				// TODO Auto-generated method stub
				openAddItemDialog(tableModel);	
			}
        		
        });
        recordSaleButton.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				// TODO Auto-generated method stub
				openRecordSaleDialog(tableModel);
			}
        		
        });
        viewSalesButton.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				// TODO Auto-generated method stub
				viewSales();	
			}
        		
        });
        billingButton.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				// TODO Auto-generated method stub
				openBillingWindow();	
			}
        		
        });

        
        frame.add(tableScrollPane, BorderLayout.CENTER);
        frame.add(buttonPanel, BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    
    public Vector<Vector<Object>> loadTableData() {
        Vector<Vector<Object>> data = new Vector<>();
        for (Item item : items) {
            Vector<Object> row = new Vector<>();
            row.add(item.getId());
            row.add(item.getName());
            row.add(item.getCost());
            row.add(item.getExpiry());
            row.add(item.getQuantity());
            data.add(row);
        }
        return data;
    }
    
    public void openUpdateItemDialog(DefaultTableModel tableModel) {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(null, "Please select an item to update.");
        }

        int itemId = (int) inventoryTable.getValueAt(selectedRow, 0);
        Item itemToUpdate = getItemById(itemId);

        if (itemToUpdate == null) {
            JOptionPane.showMessageDialog(null, "Item not found.");
            return;
        }

        JFrame updateItemFrame = new JFrame("Update Item");
        updateItemFrame.setSize(400, 300);
        updateItemFrame.setLayout(new GridLayout(5, 2));

        JLabel nameLabel = new JLabel("Name:");
        JTextField nameField = new JTextField(itemToUpdate.getName());
        JLabel costLabel = new JLabel("Cost:");
        JTextField costField = new JTextField(String.valueOf(itemToUpdate.getCost()));
        JLabel expiryLabel = new JLabel("Expiry (YYYY-MM-DD):");
        JTextField expiryField = new JTextField(itemToUpdate.getExpiry().toString());
        JLabel quantityLabel = new JLabel("Quantity:");
        JTextField quantityField = new JTextField(String.valueOf(itemToUpdate.getQuantity()));

        JButton updateButton = new JButton("Update Item");

        updateItemFrame.add(nameLabel);
        updateItemFrame.add(nameField);
        updateItemFrame.add(costLabel);
        updateItemFrame.add(costField);
        updateItemFrame.add(expiryLabel);
        updateItemFrame.add(expiryField);
        updateItemFrame.add(quantityLabel);
        updateItemFrame.add(quantityField);
        updateItemFrame.add(new JLabel());
        updateItemFrame.add(updateButton);

        updateButton.addActionListener(new ActionListener(){
 
			@Override
			public void actionPerformed(ActionEvent e) {
				// TODO Auto-generated method stub
		           try {
		                String name = nameField.getText();
		                int cost = Integer.parseInt(costField.getText());
		                Date expiry = Date.valueOf(expiryField.getText());
		                int quantity = Integer.parseInt(quantityField.getText());

		                Item updatedItem = new Item(itemToUpdate.getId(), name, cost, expiry, quantity);
		                updateItemInDatabase(updatedItem);
		                loadItemsFromDatabase();

		          
		                tableModel.setDataVector(loadTableData(),getnames());
		                updateItemFrame.dispose();
		                JOptionPane.showMessageDialog(updateItemFrame, "Item updated successfully!");
		            } catch (Exception ex) {
		                JOptionPane.showMessageDialog(updateItemFrame, "Invalid input. Please try again.");
		            }
		           
			}
        });
        updateItemFrame.setVisible(true);
    
    }
    
    public void deleteItemFromDatabase(int itemId) {
        String query = "DELETE FROM inventory WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, itemId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void openDeleteItemDialog(DefaultTableModel tableModel) {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(null, "Please select an item to delete.");
        }

        int itemId = (int) inventoryTable.getValueAt(selectedRow, 0);
        int confirmation = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete this item?", "Delete Item", JOptionPane.YES_NO_OPTION);

        if (confirmation == JOptionPane.YES_OPTION) {
            deleteItemFromDatabase(itemId);
            loadItemsFromDatabase();
            
            tableModel.setDataVector(loadTableData(),getnames());
            JOptionPane.showMessageDialog(null, "Item deleted successfully.");
        }
    }


    
    public void updateItemInDatabase(Item item) {
        String query = "UPDATE inventory SET name = ?, cost = ?, expiry = ?, quantity = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, item.getName());
            stmt.setInt(2, item.getCost());
            stmt.setDate(3, item.getExpiry());
            stmt.setInt(4, item.getQuantity());
            stmt.setInt(5, item.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public void openAddItemDialog(DefaultTableModel tableModel) {
        JFrame addItemFrame = new JFrame("Add Item");
        addItemFrame.setSize(400, 300);
        addItemFrame.setLayout(new GridLayout(5, 2));

        JLabel nameLabel = new JLabel("Name:");
        JTextField nameField = new JTextField();
        JLabel costLabel = new JLabel("Cost:");
        JTextField costField = new JTextField();
        JLabel expiryLabel = new JLabel("Expiry (YYYY-MM-DD):");
        JTextField expiryField = new JTextField();
        JLabel quantityLabel = new JLabel("Quantity:");
        JTextField quantityField = new JTextField();
        JButton submitButton = new JButton("Add Item");

        addItemFrame.add(nameLabel);
        addItemFrame.add(nameField);
        addItemFrame.add(costLabel);
        addItemFrame.add(costField);
        addItemFrame.add(expiryLabel);
        addItemFrame.add(expiryField);
        addItemFrame.add(quantityLabel);
        addItemFrame.add(quantityField);
        addItemFrame.add(new JLabel()); 
        addItemFrame.add(submitButton);

        submitButton.addActionListener(new ActionListener() {
            
			@Override
			public void actionPerformed(ActionEvent e) {
				// TODO Auto-generated method stub
				try {
	                String name = nameField.getText();
	                int cost = Integer.parseInt(costField.getText());
	                Date expiry = Date.valueOf(expiryField.getText());
	                int quantity = Integer.parseInt(quantityField.getText());
	                addItem(new Item(0, name, cost, expiry, quantity));
	                loadItemsFromDatabase();
	
	                tableModel.setDataVector(loadTableData(),getnames());
	                addItemFrame.dispose();
	                JOptionPane.showMessageDialog(addItemFrame, "Item added successfully!");
	            } catch (Exception ex) {
	                JOptionPane.showMessageDialog(addItemFrame, "Invalid input. Please try again.");
	            }
				
			}
        });
        addItemFrame.setVisible(true);
        
    }

   
    public void openRecordSaleDialog(DefaultTableModel tableModel) {
        JFrame recordSaleFrame = new JFrame("Record Sale");
        recordSaleFrame.setSize(400, 300);
        recordSaleFrame.setLayout(new GridLayout(4, 2));

        JLabel itemIdLabel = new JLabel("Item ID:");
        JTextField itemIdField = new JTextField();
        JLabel quantityLabel = new JLabel("Quantity:");
        JTextField quantityField = new JTextField();
        JLabel priceLabel = new JLabel("Sale Price:");
        JTextField priceField = new JTextField();
        JButton submitButton = new JButton("Record Sale");

        recordSaleFrame.add(itemIdLabel);
        recordSaleFrame.add(itemIdField);
        recordSaleFrame.add(quantityLabel);
        recordSaleFrame.add(quantityField);
        recordSaleFrame.add(priceLabel);
        recordSaleFrame.add(priceField);
        recordSaleFrame.add(submitButton);

        submitButton.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				// TODO Auto-generated method stub
	            try {
	                int itemId = Integer.parseInt(itemIdField.getText());
	                int quantity = Integer.parseInt(quantityField.getText());
	                int salePrice = Integer.parseInt(priceField.getText());
	                recordSale(itemId, quantity, salePrice);
	                loadItemsFromDatabase();

	                tableModel.setDataVector(loadTableData(),getnames());
	                recordSaleFrame.dispose();
	                JOptionPane.showMessageDialog(recordSaleFrame, "Sale recorded successfully!");
	            } catch (Exception ex) {
	                JOptionPane.showMessageDialog(recordSaleFrame, "Invalid input. Please try again.");
	            }				
			}

        });

        recordSaleFrame.setVisible(true);
    }

   
    public void addItem(Item item) {
        String query = "INSERT INTO inventory (name, cost, expiry, quantity) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, item.getName());
            stmt.setInt(2, item.getCost());
            stmt.setDate(3, item.getExpiry());
            stmt.setInt(4, item.getQuantity());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

   
    public void recordSale(int itemId, int quantity, int salePrice) {
        String saleQuery = "INSERT INTO sales (item_id, quantity, sale_price, sale_date) VALUES (?, ?, ?, ?)";
        String updateQuery = "UPDATE inventory SET quantity = quantity - ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement saleStmt = conn.prepareStatement(saleQuery);
             PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
            saleStmt.setInt(1, itemId);
            saleStmt.setInt(2, quantity);
            saleStmt.setInt(3, salePrice);
            saleStmt.setDate(4, new Date(System.currentTimeMillis()));
            saleStmt.executeUpdate();

            updateStmt.setInt(1, quantity);
            updateStmt.setInt(2, itemId);
            updateStmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

   
    public void viewSales() {
        JFrame salesFrame = new JFrame("Sales Records");
        salesFrame.setSize(600, 400);



        Vector<Vector<Object>> salesData = new Vector<>();
        String query = "SELECT * FROM sales";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getInt("quantity"));
                row.add(rs.getInt("sale_price"));
                row.add(rs.getDate("sale_date"));
                salesData.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        

        JTable salesTable = new JTable(new DefaultTableModel(salesData,saleheader()));
        JScrollPane scrollPane = new JScrollPane(salesTable);
        salesFrame.add(scrollPane);

        salesFrame.setVisible(true);
    }
    public Vector<String> saleheader() {
    	Vector<String> header=new Vector<>();
    	header.add("id");
    	header.add("quantity");
    	header.add("price");
    	header.add("date");

    	return header;
    }

   
    public void openBillingWindow() {
        JFrame billingFrame = new JFrame("Billing System");
        billingFrame.setSize(800, 600);
        billingFrame.setLayout(new BorderLayout());


        Vector<Vector<Object>> billData = new Vector<>();
        DefaultTableModel billTableModel = new DefaultTableModel(billData,getnames());
        JTable billTable = new JTable(billTableModel);

        JScrollPane scrollPane = new JScrollPane(billTable);

        JPanel addItemPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        JLabel itemIdLabel = new JLabel("Item ID:");
        JTextField itemIdField = new JTextField();
        JLabel quantityLabel = new JLabel("Quantity:");
        JTextField quantityField = new JTextField();
        JButton addItemButton = new JButton("Add to Bill");
        addItemPanel.add(itemIdLabel);
        addItemPanel.add(itemIdField);
        addItemPanel.add(quantityLabel);
        addItemPanel.add(quantityField);
        addItemPanel.add(new JLabel()); // Spacer
        addItemPanel.add(addItemButton);

        JPanel totalPanel = new JPanel(new BorderLayout());
        JLabel totalLabel = new JLabel("Total: $0");
        JButton generateBillButton = new JButton("Generate Bill");
        totalPanel.add(totalLabel, BorderLayout.WEST);
        totalPanel.add(generateBillButton, BorderLayout.EAST);

        billingFrame.add(scrollPane, BorderLayout.CENTER);
        billingFrame.add(addItemPanel, BorderLayout.NORTH);
        billingFrame.add(totalPanel, BorderLayout.SOUTH);

        addItemButton.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				// TODO Auto-generated method stub
	            try {
	                int itemId = Integer.parseInt(itemIdField.getText());
	                int quantity = Integer.parseInt(quantityField.getText());

	                Item item = getItemById(itemId);
	                if (item == null) {
	                    JOptionPane.showMessageDialog(billingFrame, "Item not found!");
	                 
	                }

	                if (quantity > item.getQuantity()) {
	                    JOptionPane.showMessageDialog(billingFrame, "Insufficient stock!");
	                 
	                }

	                int totalPrice = item.getCost() * quantity;

	                Vector<Object> row = new Vector<>();
	                row.add(itemId);
	                row.add(item.getName());
	                row.add(item.getCost());
	                row.add(quantity);
	                row.add(totalPrice);
	                billTableModel.addRow(row);

	                totalLabel.setText("Total: $" + calculateTotal(billData));

					itemIdField.setText(null);
					quantityField.setText(null);
	            } 
	            catch (NumberFormatException ex) {
	                JOptionPane.showMessageDialog(billingFrame, "Invalid input.");
	            }				
			}
        });

        generateBillButton.addActionListener(new ActionListener(){

			@Override
			public void actionPerformed(ActionEvent e) {
				// TODO Auto-generated method stub
				 saveBillToDatabase(billData);
		            billTableModel.setRowCount(0);
		            totalLabel.setText("Total: $0");
		            JOptionPane.showMessageDialog(billingFrame, "Bill generated successfully!");
		            
		           
			}});

        billingFrame.setVisible(true);
    }

    public Item getItemById(int itemId) {
        for (Item item : items) {
            if (item.getId() == itemId) {
            	return item;
            }
        }
        return null;
    }

    public int calculateTotal(Vector<Vector<Object>> billData) {
        int total = 0;
        for (Vector<Object> row : billData) {
            total += (int) row.get(4);
        }
        return total;
    }

    public void saveBillToDatabase(Vector<Vector<Object>> billData) {
        for (Vector<Object> row : billData) {
            int itemId = (int) row.get(0);
            int quantity = (int) row.get(3);
            int salePrice = (int) row.get(4);
            recordSale(itemId, quantity, salePrice);
        }
    }

    public static void main(String args[]) {
    	  try {
              UIManager.setLookAndFeel(new FlatDarculaLaf());
          } 
    	  catch (Exception e) {
              e.printStackTrace();
          }
    	  InventorySystem inv=new InventorySystem();
    	  inv.displayGUI();    	
    }
}

class Item {
    private  int id;
    private  String name;
    private  int cost;
    private  Date expiry;
    private  int quantity;

    public Item(int id, String name, int cost, Date expiry, int quantity) {
        this.id = id;
        this.name = name;
        this.cost = cost;
        this.expiry = expiry;
        this.quantity = quantity;
    }

    public int getId() { 
    	return id;
    	}
    public String getName() {
    	return name;
    	}
    public int getCost() {
    	return cost; 
    	}
    public Date getExpiry() {
    	return expiry; 
    	}
    public int getQuantity() {
    	return quantity;
    	}
}
