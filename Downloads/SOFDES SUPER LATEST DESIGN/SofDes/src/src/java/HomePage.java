package src.java;


import java.awt.BorderLayout;
import java.awt.Color;
import java.sql.Connection;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import src.java.Class.Connection_Provider;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.ui.RectangleInsets;


public class HomePage extends javax.swing.JFrame {
    JPanel selectedPanel = null;

    Color HoverEnterColor,DefaultColor,ClickedColor;

    /**
     * Creates new form HomePage
     */
    
    //Center the frame
    public HomePage() {
        initComponents();
        this.setLocationRelativeTo(null);
        HoverEnterColor=new Color(98,111,71);
        DefaultColor=new Color(164,180,101);
        ClickedColor=new Color(188,129,68);
        getContentPane().setBackground(new Color(245, 236, 213));
    if (LogIn.uname != null) {
        usernameDisplay.setText(LogIn.uname.getText());
    } else {
        usernameDisplay.setText(""); 
    }
        
        showDate();
        showTime();
        tracking();
        pieChart();
        salesGraph();
    }
    void showDate(){
        Date d =  new Date();   //condtructor
        SimpleDateFormat s = new SimpleDateFormat("dd/MM/yyyy");  //constructor
        Date.setText("Date: "+ s.format(d));
    }
    
    void showTime(){
        new Timer(0, new ActionListener(){

            public void actionPerformed(ActionEvent e) {
                Date d = new Date();   //constructor amor
                SimpleDateFormat s = new SimpleDateFormat("hh:mm:ss a");
                Time.setText(s.format(d));
            }
           }        
        ).start();
        
    }
    private void setSelectedPanel(JPanel panel) {
    if (selectedPanel != null) {
        selectedPanel.setBackground(DefaultColor);
    }
    panel.setBackground(ClickedColor);
    selectedPanel = panel;
} 
    
private void tracking() {
    String query = "SELECT COALESCE(SUM(Total), 0) AS total_income " +
                   "FROM sofdes_order " +
                   "WHERE MONTH(Order_date) = MONTH(CURRENT_DATE) " +
                   "AND YEAR(Order_date) = YEAR(CURRENT_DATE);";

    try (Connection conn = Connection_Provider.getCon();
         PreparedStatement stmt = conn.prepareStatement(query);
         ResultSet rs = stmt.executeQuery()) {

        if (rs.next()) { 
            
            //INCOME
            double totalIncome = rs.getDouble("total_income");  
            income.setText(String.format("₱ " + "%.2f", totalIncome)); 
            
            // EXPENSES
            double product = totalIncome * 0.4;
            double productShipping = totalIncome * 0.15;
            double misc = totalIncome * 0.1;
            double totalExpenses = product + productShipping + misc;
            totalexpenses.setText(String.format("₱ " + "%.2f", totalExpenses));
            
            //PROFIT     
            double profit = totalIncome - totalExpenses;
            Profit.setText(String.format("₱ " + "%.2f", profit));
            
        } else {
            income.setText("0.00");  
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
}

    private void pieChart() {
        DefaultPieDataset dataset = new DefaultPieDataset();

            String query = "SELECT Category, COALESCE(SUM(Quantity), 0) AS total_quantity " +
                           "FROM sofdes_order " +
                           "GROUP BY Category " +
                           "ORDER BY total_quantity DESC;";

                try (Connection conn = Connection_Provider.getCon();
                     PreparedStatement stmt = conn.prepareStatement(query);
                     ResultSet rs = stmt.executeQuery()) {

                    while (rs.next()) {
                        String category = rs.getString("Category");
                        double totalQuantity = rs.getDouble("total_quantity");
                        dataset.setValue(category, totalQuantity);
                    }

                } catch (Exception e) {
                    e.printStackTrace();
            }


        JFreeChart chart = ChartFactory.createPieChart(null, dataset, false, true, false);
        chart.setBackgroundPaint(Color.WHITE); 


        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setInsets(new RectangleInsets(0, 0, 0, 0)); 
        plot.setBackgroundPaint(Color.WHITE); 

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(pie.getSize()); 
        chartPanel.setOpaque(false); 


        pie.setLayout(new BorderLayout());
        pie.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2)); 
        pie.setBackground(Color.WHITE); 


        pie.removeAll();
        pie.add(chartPanel, BorderLayout.CENTER);
        pie.revalidate();
        pie.repaint();
    }
    
    private void salesGraph() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();


            Map<String, Double> monthlySales = new LinkedHashMap<>();
            for (int month = 1; month <= 12; month++) {
                String monthLabel = String.format("%02d", month);
                monthlySales.put(monthLabel, 0.0); 
            }

        String query = "SELECT MONTH(Order_date) AS month, COALESCE(SUM(Total), 0) AS total_sales " +
                       "FROM sofdes_order " +
                       "WHERE YEAR(Order_date) = YEAR(CURRENT_DATE) " +
                       "GROUP BY MONTH(Order_date) " +
                       "ORDER BY month ASC;";

        try (Connection conn = Connection_Provider.getCon();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String monthLabel = String.format("%02d", rs.getInt("month"));
                double totalSales = rs.getDouble("total_sales");
                monthlySales.put(monthLabel, totalSales); 
            }

        } catch (Exception e) {
            e.printStackTrace();
        }


        for (Map.Entry<String, Double> entry : monthlySales.entrySet()) {
            dataset.addValue(entry.getValue(), "Sales", entry.getKey());
        }


        JFreeChart barChart = ChartFactory.createBarChart(
            null, "Month", "Total Sales", dataset,
            PlotOrientation.VERTICAL, false, true, false);

        CategoryPlot plot = barChart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE); 
        plot.getRangeAxis().setRange(10000, 100000);

        ChartPanel chartPanel = new ChartPanel(barChart);
        chartPanel.setPreferredSize(salesgraph.getSize());

        salesgraph.setLayout(new BorderLayout());
        salesgraph.removeAll();
        salesgraph.add(chartPanel, BorderLayout.CENTER);
        salesgraph.revalidate();
        salesgraph.repaint();
    }

    @SuppressWarnings("unchecked")
    
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        Time = new javax.swing.JLabel();
        homeExitBtn = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        usernameDisplay = new javax.swing.JLabel();
        Date = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        inventoryBtn = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        budgetBtn = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        accountBtn = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        Monitor = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        income = new javax.swing.JLabel();
        asd = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        totalexpenses = new javax.swing.JLabel();
        cv = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        Profit = new javax.swing.JLabel();
        vc = new javax.swing.JLabel();
        pie = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        salesgraph = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);

        jPanel1.setBackground(new java.awt.Color(245, 236, 213));
        jPanel1.setMinimumSize(new java.awt.Dimension(1200, 630));
        jPanel1.setPreferredSize(new java.awt.Dimension(1100, 630));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel5.setBackground(new java.awt.Color(98, 111, 71));
        jPanel5.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        Time.setFont(new java.awt.Font("Perpetua", 1, 24)); // NOI18N
        Time.setForeground(new java.awt.Color(242, 242, 242));
        Time.setText("Time:");

        homeExitBtn.setIcon(new javax.swing.ImageIcon(getClass().getResource("/elements/Exit_Logo_70x70.png"))); // NOI18N
        homeExitBtn.setBorder(null);
        homeExitBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                homeExitBtnActionPerformed(evt);
            }
        });

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/elements/HomeIcon.png"))); // NOI18N

        usernameDisplay.setFont(new java.awt.Font("Perpetua", 1, 36)); // NOI18N
        usernameDisplay.setForeground(new java.awt.Color(242, 242, 242));
        usernameDisplay.setText("Username");

        Date.setFont(new java.awt.Font("Perpetua", 1, 24)); // NOI18N
        Date.setForeground(new java.awt.Color(242, 242, 242));
        Date.setText("Date:");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(jLabel1)
                .addGap(30, 30, 30)
                .addComponent(usernameDisplay, javax.swing.GroupLayout.PREFERRED_SIZE, 420, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 344, Short.MAX_VALUE)
                .addComponent(Time, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(homeExitBtn)
                .addGap(29, 29, 29))
            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                    .addContainerGap(669, Short.MAX_VALUE)
                    .addComponent(Date, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(317, 317, 317)))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(homeExitBtn)
                .addContainerGap(22, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel1)
                            .addComponent(Time, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(14, 14, 14))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                        .addComponent(usernameDisplay, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(25, 25, 25))))
            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                    .addContainerGap(43, Short.MAX_VALUE)
                    .addComponent(Date, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(12, 12, 12)))
        );

        jPanel1.add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1200, 110));

        jPanel2.setBackground(new java.awt.Color(164, 180, 101));
        jPanel2.setFocusCycleRoot(true);
        jPanel2.setPreferredSize(new java.awt.Dimension(394, 530));

        inventoryBtn.setBackground(new java.awt.Color(164, 180, 101));
        inventoryBtn.setPreferredSize(new java.awt.Dimension(320, 174));
        inventoryBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                inventoryBtnMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                inventoryBtnMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                inventoryBtnMouseExited(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Perpetua", 1, 25)); // NOI18N
        jLabel2.setText("Inventory");

        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/elements/Inventory.png"))); // NOI18N

        javax.swing.GroupLayout inventoryBtnLayout = new javax.swing.GroupLayout(inventoryBtn);
        inventoryBtn.setLayout(inventoryBtnLayout);
        inventoryBtnLayout.setHorizontalGroup(
            inventoryBtnLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, inventoryBtnLayout.createSequentialGroup()
                .addContainerGap(33, Short.MAX_VALUE)
                .addComponent(jLabel6)
                .addGap(29, 29, 29)
                .addComponent(jLabel2)
                .addGap(83, 83, 83))
        );
        inventoryBtnLayout.setVerticalGroup(
            inventoryBtnLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(inventoryBtnLayout.createSequentialGroup()
                .addGroup(inventoryBtnLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(inventoryBtnLayout.createSequentialGroup()
                        .addGap(72, 72, 72)
                        .addComponent(jLabel2))
                    .addGroup(inventoryBtnLayout.createSequentialGroup()
                        .addGap(51, 51, 51)
                        .addComponent(jLabel6)))
                .addContainerGap(53, Short.MAX_VALUE))
        );

        budgetBtn.setBackground(new java.awt.Color(164, 180, 101));
        budgetBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                budgetBtnMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                budgetBtnMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                budgetBtnMouseExited(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Perpetua", 1, 25)); // NOI18N
        jLabel4.setText("Budget");

        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/elements/Budget.png"))); // NOI18N

        javax.swing.GroupLayout budgetBtnLayout = new javax.swing.GroupLayout(budgetBtn);
        budgetBtn.setLayout(budgetBtnLayout);
        budgetBtnLayout.setHorizontalGroup(
            budgetBtnLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, budgetBtnLayout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addComponent(jLabel7)
                .addGap(46, 46, 46)
                .addComponent(jLabel4)
                .addContainerGap(144, Short.MAX_VALUE))
        );
        budgetBtnLayout.setVerticalGroup(
            budgetBtnLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(budgetBtnLayout.createSequentialGroup()
                .addGroup(budgetBtnLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(budgetBtnLayout.createSequentialGroup()
                        .addGap(77, 77, 77)
                        .addComponent(jLabel4))
                    .addGroup(budgetBtnLayout.createSequentialGroup()
                        .addGap(54, 54, 54)
                        .addComponent(jLabel7)))
                .addContainerGap(63, Short.MAX_VALUE))
        );

        accountBtn.setBackground(new java.awt.Color(164, 180, 101));
        accountBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                accountBtnMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                accountBtnMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                accountBtnMouseExited(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Perpetua", 1, 25)); // NOI18N
        jLabel3.setText("Account ");

        jLabel5.setFont(new java.awt.Font("Perpetua", 1, 25)); // NOI18N
        jLabel5.setText("Management");

        jLabel8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/elements/Accounts.png"))); // NOI18N

        javax.swing.GroupLayout accountBtnLayout = new javax.swing.GroupLayout(accountBtn);
        accountBtn.setLayout(accountBtnLayout);
        accountBtnLayout.setHorizontalGroup(
            accountBtnLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(accountBtnLayout.createSequentialGroup()
                .addContainerGap(36, Short.MAX_VALUE)
                .addComponent(jLabel8)
                .addGap(18, 18, 18)
                .addGroup(accountBtnLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, accountBtnLayout.createSequentialGroup()
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(73, 73, 73))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, accountBtnLayout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addGap(94, 94, 94))))
        );
        accountBtnLayout.setVerticalGroup(
            accountBtnLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(accountBtnLayout.createSequentialGroup()
                .addGap(51, 51, 51)
                .addGroup(accountBtnLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel8)
                    .addGroup(accountBtnLayout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel5)))
                .addContainerGap(106, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(inventoryBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 321, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(accountBtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(budgetBtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addComponent(inventoryBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(budgetBtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(accountBtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 110, 280, 520));

        Monitor.setBackground(new java.awt.Color(245, 236, 213));

        jPanel3.setBackground(new java.awt.Color(245, 236, 213));
        jPanel3.setBorder(javax.swing.BorderFactory.createMatteBorder(15, 2, 2, 2, new java.awt.Color(98, 111, 71)));
        jPanel3.setMaximumSize(new java.awt.Dimension(160, 120));
        jPanel3.setMinimumSize(new java.awt.Dimension(160, 120));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        income.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        income.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        income.setText("00000");
        income.setToolTipText("");
        jPanel3.add(income, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 30, 150, 50));

        asd.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        asd.setText("Income");

        jPanel4.setBackground(new java.awt.Color(245, 236, 213));
        jPanel4.setBorder(javax.swing.BorderFactory.createMatteBorder(15, 2, 2, 2, new java.awt.Color(98, 111, 71)));
        jPanel4.setMaximumSize(new java.awt.Dimension(160, 120));
        jPanel4.setMinimumSize(new java.awt.Dimension(160, 120));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        totalexpenses.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        totalexpenses.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        totalexpenses.setText("00000");
        totalexpenses.setToolTipText("");
        jPanel4.add(totalexpenses, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 30, 150, 50));

        cv.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        cv.setText("Expenses");

        jPanel6.setBackground(new java.awt.Color(245, 236, 213));
        jPanel6.setBorder(javax.swing.BorderFactory.createMatteBorder(15, 2, 2, 2, new java.awt.Color(98, 111, 71)));
        jPanel6.setMaximumSize(new java.awt.Dimension(160, 120));
        jPanel6.setMinimumSize(new java.awt.Dimension(160, 120));
        jPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        Profit.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        Profit.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        Profit.setText("00000");
        Profit.setToolTipText("");
        jPanel6.add(Profit, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 30, 150, 50));

        vc.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        vc.setText("Profit");

        pie.setBackground(new java.awt.Color(255, 255, 255));
        pie.setBorder(javax.swing.BorderFactory.createMatteBorder(15, 2, 2, 2, new java.awt.Color(98, 111, 71)));

        javax.swing.GroupLayout pieLayout = new javax.swing.GroupLayout(pie);
        pie.setLayout(pieLayout);
        pieLayout.setHorizontalGroup(
            pieLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 503, Short.MAX_VALUE)
        );
        pieLayout.setVerticalGroup(
            pieLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 294, Short.MAX_VALUE)
        );

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setText("Top Selling Products");

        salesgraph.setBackground(new java.awt.Color(255, 255, 255));
        salesgraph.setBorder(javax.swing.BorderFactory.createMatteBorder(15, 2, 2, 2, new java.awt.Color(98, 111, 71)));

        javax.swing.GroupLayout salesgraphLayout = new javax.swing.GroupLayout(salesgraph);
        salesgraph.setLayout(salesgraphLayout);
        salesgraphLayout.setHorizontalGroup(
            salesgraphLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 351, Short.MAX_VALUE)
        );
        salesgraphLayout.setVerticalGroup(
            salesgraphLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel10.setText("Yearly Sales Trend");
        jLabel10.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout MonitorLayout = new javax.swing.GroupLayout(Monitor);
        Monitor.setLayout(MonitorLayout);
        MonitorLayout.setHorizontalGroup(
            MonitorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(MonitorLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(MonitorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pie, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(MonitorLayout.createSequentialGroup()
                        .addGroup(MonitorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(asd))
                        .addGroup(MonitorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(MonitorLayout.createSequentialGroup()
                                .addGap(27, 27, 27)
                                .addComponent(cv)
                                .addGap(112, 112, 112))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, MonitorLayout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(MonitorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel9)
                                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)))
                        .addGroup(MonitorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(vc))))
                .addGroup(MonitorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(MonitorLayout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addComponent(salesgraph, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(13, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, MonitorLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(94, 94, 94))))
        );
        MonitorLayout.setVerticalGroup(
            MonitorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(MonitorLayout.createSequentialGroup()
                .addGap(7, 7, 7)
                .addGroup(MonitorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(asd)
                    .addComponent(cv)
                    .addComponent(vc)
                    .addComponent(jLabel10))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(MonitorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(MonitorLayout.createSequentialGroup()
                        .addGroup(MonitorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, Short.MAX_VALUE)
                        .addComponent(jLabel9)
                        .addGap(5, 5, 5)
                        .addComponent(pie, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(salesgraph, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );

        jPanel1.add(Monitor, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 110, 920, 520));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 1200, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void homeExitBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_homeExitBtnActionPerformed
        int a = JOptionPane.showConfirmDialog(null, "Do you want to logout?", "Admin", JOptionPane.YES_NO_OPTION);
        if (a == 0){
            LogIn login = new LogIn();
            login.setVisible(true);
            login.pack();
            this.dispose();
        }
    }//GEN-LAST:event_homeExitBtnActionPerformed

    private void inventoryBtnMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_inventoryBtnMouseClicked
        // TODO add your handling code here:
        InventoryPage inv =new InventoryPage();
        Monitor.removeAll();
        Monitor.add(inv).setVisible(true);
        setSelectedPanel(inventoryBtn);

    }//GEN-LAST:event_inventoryBtnMouseClicked

    private void budgetBtnMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_budgetBtnMouseClicked
        // TODO add your handling code here:
        Budget bud =new Budget();
        Monitor.removeAll();    
        Monitor.add(bud).setVisible(true);
        setSelectedPanel(budgetBtn);
    }//GEN-LAST:event_budgetBtnMouseClicked

    private void accountBtnMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_accountBtnMouseClicked
        // TODO add your handling code here:
        AccountLog acc =new AccountLog();
        Monitor.removeAll();
        Monitor.add(acc).setVisible(true);
        setSelectedPanel(accountBtn);
    }//GEN-LAST:event_accountBtnMouseClicked

    private void inventoryBtnMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_inventoryBtnMouseEntered
        if (selectedPanel != inventoryBtn) {
            inventoryBtn.setBackground(HoverEnterColor);
        }
    }//GEN-LAST:event_inventoryBtnMouseEntered

    private void budgetBtnMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_budgetBtnMouseEntered
        if (selectedPanel != budgetBtn) {
            budgetBtn.setBackground(HoverEnterColor);
        }
    }//GEN-LAST:event_budgetBtnMouseEntered

    private void accountBtnMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_accountBtnMouseEntered
        if (selectedPanel != accountBtn) {
            accountBtn.setBackground(HoverEnterColor);
        }
    }//GEN-LAST:event_accountBtnMouseEntered

    private void inventoryBtnMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_inventoryBtnMouseExited
        if (selectedPanel != inventoryBtn) {
            inventoryBtn.setBackground(DefaultColor);
        }
    }//GEN-LAST:event_inventoryBtnMouseExited

    private void budgetBtnMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_budgetBtnMouseExited
        if (selectedPanel != budgetBtn) {
            budgetBtn.setBackground(DefaultColor);
        }
    }//GEN-LAST:event_budgetBtnMouseExited

    private void accountBtnMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_accountBtnMouseExited
        if (selectedPanel != accountBtn) {
            accountBtn.setBackground(DefaultColor);
        }
    }//GEN-LAST:event_accountBtnMouseExited

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(HomePage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(HomePage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(HomePage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(HomePage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new HomePage().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel Date;
    public static javax.swing.JPanel Monitor;
    private javax.swing.JLabel Profit;
    private javax.swing.JLabel Time;
    private javax.swing.JPanel accountBtn;
    private javax.swing.JLabel asd;
    private javax.swing.JPanel budgetBtn;
    private javax.swing.JLabel cv;
    private javax.swing.JButton homeExitBtn;
    private javax.swing.JLabel income;
    private javax.swing.JPanel inventoryBtn;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel pie;
    private javax.swing.JPanel salesgraph;
    private javax.swing.JLabel totalexpenses;
    private javax.swing.JLabel usernameDisplay;
    private javax.swing.JLabel vc;
    // End of variables declaration//GEN-END:variables

}
