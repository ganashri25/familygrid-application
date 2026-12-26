package com.familygrid.desktop;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 * Native Java Swing desktop application for FamilyGrid (zero HTML, CSS, or JavaScript).
 * Includes Login, Signup, Dashboard, Members, Measurements, Brands, Sizes, Purchases, and Settings,
 * connected to the same FastAPI Python backend.
 */
public final class FamilyGridDesktopApp extends JFrame {

    private static final Pattern EMAIL_RE = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern MOBILE_RE = Pattern.compile("^\\+?[0-9]{10,15}$");

    private final ApiClient api = new ApiClient();
    private final LocalStore store = new LocalStore();

    private final CardLayout rootLayout = new CardLayout();
    private final JPanel rootPanel = new JPanel(rootLayout);

    private final CardLayout contentLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(contentLayout);

    private JLabel welcomeLabel;
    private JLabel memberCountLabel;
    private JLabel brandCountLabel;
    private JLabel measurementCountLabel;
    private JLabel purchaseCountLabel;
    private JLabel syncStatusLabel;

    private DefaultTableModel membersModel;
    private DefaultTableModel measurementsModel;
    private DefaultTableModel brandsModel;
    private DefaultTableModel sizesModel;
    private DefaultTableModel purchasesModel;

    public FamilyGridDesktopApp() {
        super("FamilyGrid — Save family clothing sizes by brand");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 700);
        setMinimumSize(new Dimension(920, 620));
        setLocationRelativeTo(null);

        rootPanel.add(buildLoginView(), "LOGIN");
        rootPanel.add(buildSignupView(), "SIGNUP");
        rootPanel.add(buildMainShell(), "MAIN");

        setContentPane(rootPanel);
        rootLayout.show(rootPanel, "LOGIN");
    }

    // ---------------------------------------------------------------------
    // LOGIN & SIGNUP
    // ---------------------------------------------------------------------

    private JPanel buildLoginView() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(Theme.CREAM);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.WHITE);
        card.setBorder(Theme.cardBorder());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.weightx = 1.0;

        JLabel title = new JLabel("FamilyGrid");
        title.setFont(Theme.FONT_HERO);
        title.setForeground(Theme.NAVY);
        c.gridy = 0;
        card.add(title, c);

        JLabel tag = new JLabel("Save family clothing sizes by brand");
        tag.setFont(Theme.FONT_SUBTITLE);
        tag.setForeground(Theme.TEAL);
        c.gridy = 1;
        card.add(tag, c);

        JTextField emailField = new JTextField(26);
        JPasswordField passField = new JPasswordField(26);
        char defaultEcho = passField.getEchoChar();

        c.gridy = 2;
        card.add(new JLabel("Email"), c);
        c.gridy = 3;
        card.add(emailField, c);

        c.gridy = 4;
        card.add(new JLabel("Password"), c);
        c.gridy = 5;
        card.add(passField, c);

        JCheckBox showPass = new JCheckBox("Show Password");
        showPass.setBackground(Theme.WHITE);
        showPass.addActionListener(e -> passField.setEchoChar(showPass.isSelected() ? (char) 0 : defaultEcho));
        c.gridy = 6;
        card.add(showPass, c);

        JLabel status = new JLabel(" ");
        status.setFont(Theme.FONT_SMALL);
        status.setForeground(Theme.CORAL);
        c.gridy = 7;
        card.add(status, c);

        JButton loginBtn = Theme.primaryButton("Login");
        JButton forgotBtn = Theme.secondaryButton("Forgot Password?");
        JButton signupBtn = Theme.navyButton("Create Account");

        loginBtn.addActionListener(e -> {
            String email = emailField.getText().trim();
            String password = new String(passField.getPassword());
            if (!EMAIL_RE.matcher(email).matches()) {
                status.setText("Please enter a valid email address.");
                return;
            }
            if (password.length() < 6) {
                status.setText("Password must be at least 6 characters.");
                return;
            }
            loginBtn.setEnabled(false);
            status.setForeground(Theme.NAVY);
            status.setText("Signing in…");
            new SwingWorker<ApiClient.ApiResult, Void>() {
                @Override
                protected ApiClient.ApiResult doInBackground() {
                    return api.login(email, password);
                }

                @Override
                protected void done() {
                    loginBtn.setEnabled(true);
                    try {
                        ApiClient.ApiResult res = get();
                        if (res.success) {
                            status.setForeground(Theme.TEAL);
                            status.setText(res.message);
                            refreshDashboard();
                            rootLayout.show(rootPanel, "MAIN");
                        } else {
                            status.setForeground(Theme.CORAL);
                            status.setText(res.message);
                        }
                    } catch (Exception ex) {
                        status.setForeground(Theme.CORAL);
                        status.setText("Login failed: " + ex.getMessage());
                    }
                }
            }.execute();
        });

        forgotBtn.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(this, "Enter your registered email:", emailField.getText().trim());
            if (input == null || input.trim().isEmpty()) {
                return;
            }
            ApiClient.ApiResult res = api.forgotPassword(input.trim());
            JOptionPane.showMessageDialog(this, res.message, "Reset Password", JOptionPane.INFORMATION_MESSAGE);
        });

        signupBtn.addActionListener(e -> rootLayout.show(rootPanel, "SIGNUP"));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        btnRow.setBackground(Theme.WHITE);
        btnRow.add(loginBtn);
        btnRow.add(forgotBtn);
        c.gridy = 8;
        card.add(btnRow, c);

        c.gridy = 9;
        card.add(signupBtn, c);

        outer.add(card);
        return outer;
    }

    private JPanel buildSignupView() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(Theme.CREAM);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.WHITE);
        card.setBorder(Theme.cardBorder());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 6, 5, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.weightx = 1.0;

        JLabel title = new JLabel("Create FamilyGrid Account");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.NAVY);
        c.gridy = 0;
        card.add(title, c);

        JTextField nameField = new JTextField(26);
        JTextField emailField = new JTextField(26);
        JTextField mobileField = new JTextField(26);
        JPasswordField passField = new JPasswordField(26);
        JPasswordField confirmField = new JPasswordField(26);

        c.gridy = 1; card.add(new JLabel("Full Name"), c);
        c.gridy = 2; card.add(nameField, c);
        c.gridy = 3; card.add(new JLabel("Email"), c);
        c.gridy = 4; card.add(emailField, c);
        c.gridy = 5; card.add(new JLabel("Mobile (10-15 digits)"), c);
        c.gridy = 6; card.add(mobileField, c);
        c.gridy = 7; card.add(new JLabel("Password (min 6 chars)"), c);
        c.gridy = 8; card.add(passField, c);
        c.gridy = 9; card.add(new JLabel("Confirm Password"), c);
        c.gridy = 10; card.add(confirmField, c);

        JLabel status = new JLabel(" ");
        status.setFont(Theme.FONT_SMALL);
        status.setForeground(Theme.CORAL);
        c.gridy = 11;
        card.add(status, c);

        JButton createBtn = Theme.primaryButton("Create Account");
        JButton backBtn = Theme.secondaryButton("Back to Login");

        createBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String mobile = mobileField.getText().trim().replaceAll("[\\s\\-()]", "");
            String pass = new String(passField.getPassword());
            String confirm = new String(confirmField.getPassword());

            if (name.length() < 2) { status.setText("Please enter your full name."); return; }
            if (!EMAIL_RE.matcher(email).matches()) { status.setText("Please enter a valid email."); return; }
            if (!MOBILE_RE.matcher(mobile).matches()) { status.setText("Enter a valid mobile number."); return; }
            if (pass.length() < 6) { status.setText("Password must be at least 6 characters."); return; }
            if (!pass.equals(confirm)) { status.setText("Passwords do not match."); return; }

            createBtn.setEnabled(false);
            status.setForeground(Theme.NAVY);
            status.setText("Creating account…");
            new SwingWorker<ApiClient.ApiResult, Void>() {
                @Override
                protected ApiClient.ApiResult doInBackground() {
                    return api.signup(name, email, mobile, pass);
                }

                @Override
                protected void done() {
                    createBtn.setEnabled(true);
                    try {
                        ApiClient.ApiResult res = get();
                        if (res.success) {
                            JOptionPane.showMessageDialog(FamilyGridDesktopApp.this,
                                    "Account created! Please login normally.", "Signup Successful",
                                    JOptionPane.INFORMATION_MESSAGE);
                            rootLayout.show(rootPanel, "LOGIN");
                        } else {
                            status.setForeground(Theme.CORAL);
                            status.setText(res.message);
                        }
                    } catch (Exception ex) {
                        status.setForeground(Theme.CORAL);
                        status.setText("Signup failed: " + ex.getMessage());
                    }
                }
            }.execute();
        });

        backBtn.addActionListener(e -> rootLayout.show(rootPanel, "LOGIN"));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        row.setBackground(Theme.WHITE);
        row.add(createBtn);
        row.add(backBtn);
        c.gridy = 12;
        card.add(row, c);

        outer.add(card);
        return outer;
    }

    // ---------------------------------------------------------------------
    // MAIN SHELL (SIDEBAR + CONTENT CARDS)
    // ---------------------------------------------------------------------

    private JPanel buildMainShell() {
        JPanel shell = new JPanel(new BorderLayout());

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.NAVY);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 14, 20, 14));

        JLabel logo = new JLabel("FamilyGrid");
        logo.setFont(Theme.FONT_HERO);
        logo.setForeground(Theme.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(logo);

        JLabel sub = new JLabel("Desktop Edition");
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(Theme.TEAL_LIGHT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(sub);
        sidebar.add(Box.createVerticalStrut(24));

        String[] navItems = {"Dashboard", "Members", "Measurements", "Brands", "Sizes", "Purchases", "Settings"};
        for (String item : navItems) {
            JButton btn = new JButton(item);
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            btn.setFont(Theme.FONT_SUBTITLE);
            btn.setForeground(Theme.WHITE);
            btn.setBackground(Theme.NAVY_DARK);
            btn.setOpaque(true);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            btn.addActionListener(e -> {
                if ("Dashboard".equals(item)) refreshDashboard();
                contentLayout.show(contentPanel, item.toUpperCase());
            });
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(8));
        }

        // Content cards
        contentPanel.setBackground(Theme.CREAM);
        contentPanel.add(buildDashboardPage(), "DASHBOARD");
        contentPanel.add(buildMembersPage(), "MEMBERS");
        contentPanel.add(buildMeasurementsPage(), "MEASUREMENTS");
        contentPanel.add(buildBrandsPage(), "BRANDS");
        contentPanel.add(buildSizesPage(), "SIZES");
        contentPanel.add(buildPurchasesPage(), "PURCHASES");
        contentPanel.add(buildSettingsPage(), "SETTINGS");

        shell.add(sidebar, BorderLayout.WEST);
        shell.add(contentPanel, BorderLayout.CENTER);
        return shell;
    }

    private JPanel buildDashboardPage() {
        JPanel page = new JPanel(new BorderLayout(14, 14));
        page.setBackground(Theme.CREAM);
        page.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel hero = new JPanel(new BorderLayout());
        hero.setBackground(Theme.NAVY);
        hero.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        welcomeLabel = new JLabel("Welcome to FamilyGrid!");
        welcomeLabel.setFont(Theme.FONT_HERO);
        welcomeLabel.setForeground(Theme.WHITE);
        hero.add(welcomeLabel, BorderLayout.NORTH);
        JLabel heroSub = new JLabel("Save family clothing sizes by brand • Connected to FastAPI backend");
        heroSub.setForeground(Theme.TEAL_LIGHT);
        hero.add(heroSub, BorderLayout.SOUTH);
        page.add(hero, BorderLayout.NORTH);

        JPanel metrics = new JPanel(new GridLayout(2, 2, 12, 12));
        metrics.setBackground(Theme.CREAM);
        memberCountLabel = new JLabel("0");
        brandCountLabel = new JLabel("0");
        measurementCountLabel = new JLabel("0");
        purchaseCountLabel = new JLabel("0");
        metrics.add(metricCard("Family Members", memberCountLabel, Theme.NAVY));
        metrics.add(metricCard("Brands", brandCountLabel, Theme.TEAL));
        metrics.add(metricCard("Measurements", measurementCountLabel, Theme.TEAL));
        metrics.add(metricCard("Recent Purchases", purchaseCountLabel, Theme.CORAL));
        page.add(metrics, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(10, 10));
        bottom.setBackground(Theme.WHITE);
        bottom.setBorder(Theme.cardBorder());
        syncStatusLabel = new JLabel("Ready to sync with " + api.getBaseUrl());
        syncStatusLabel.setForeground(Theme.TEXT_MUTED);
        bottom.add(syncStatusLabel, BorderLayout.NORTH);

        JPanel quick = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        quick.setBackground(Theme.WHITE);
        JButton qMember = Theme.primaryButton("Add Member");
        qMember.addActionListener(e -> contentLayout.show(contentPanel, "MEMBERS"));
        JButton qMeas = Theme.navyButton("Add Measurement");
        qMeas.addActionListener(e -> contentLayout.show(contentPanel, "MEASUREMENTS"));
        JButton qBrand = Theme.dangerButton("Add Brand");
        qBrand.addActionListener(e -> contentLayout.show(contentPanel, "BRANDS"));
        JButton qSize = Theme.secondaryButton("Add Size");
        qSize.addActionListener(e -> contentLayout.show(contentPanel, "SIZES"));
        JButton qSync = Theme.primaryButton("Sync Backend");
        qSync.addActionListener(e -> {
            ApiClient.ApiResult res = api.getDashboardSummary();
            syncStatusLabel.setText(res.message);
            if (res.success) {
                memberCountLabel.setText(String.valueOf(ApiClient.extractInt(res.rawBody, "family_members")));
                brandCountLabel.setText(String.valueOf(ApiClient.extractInt(res.rawBody, "brands")));
                measurementCountLabel.setText(String.valueOf(ApiClient.extractInt(res.rawBody, "measurements")));
                purchaseCountLabel.setText(String.valueOf(ApiClient.extractInt(res.rawBody, "purchases")));
            }
        });
        quick.add(qMember);
        quick.add(qMeas);
        quick.add(qBrand);
        quick.add(qSize);
        quick.add(qSync);
        bottom.add(quick, BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);
        return page;
    }

    private JPanel metricCard(String title, JLabel countLabel, java.awt.Color accent) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.WHITE);
        card.setBorder(Theme.cardBorder());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        countLabel.setFont(Theme.FONT_HERO);
        countLabel.setForeground(accent);
        c.gridy = 0;
        card.add(countLabel, c);
        JLabel t = new JLabel(title);
        t.setFont(Theme.FONT_SUBTITLE);
        t.setForeground(Theme.TEXT_MUTED);
        c.gridy = 1;
        card.add(t, c);
        return card;
    }

    private void refreshDashboard() {
        String name = api.getUserName();
        welcomeLabel.setText(name.isEmpty() ? "Welcome to FamilyGrid!" : "Welcome back, " + name + "!");
        memberCountLabel.setText(String.valueOf(store.members.size()));
        brandCountLabel.setText(String.valueOf(store.brands.size()));
        measurementCountLabel.setText(String.valueOf(store.measurements.size()));
        purchaseCountLabel.setText(String.valueOf(store.purchases.size()));
    }

    // ---------------------------------------------------------------------
    // CRUD PAGES
    // ---------------------------------------------------------------------

    private JPanel buildMembersPage() {
        membersModel = new DefaultTableModel(new String[]{"Name", "Relationship", "Age / DOB", "Notes"}, 0);
        JTable table = new JTable(membersModel);
        return crudPage("Family Members", table,
                () -> {
                    String name = JOptionPane.showInputDialog(this, "Member Name:");
                    if (name == null || name.isBlank()) return;
                    String rel = JOptionPane.showInputDialog(this, "Relationship (e.g. Parent, Child):");
                    String dob = JOptionPane.showInputDialog(this, "Age / Date of Birth:");
                    String notes = JOptionPane.showInputDialog(this, "Notes:");
                    store.members.add(new LocalStore.Member(name.trim(), safe(rel), safe(dob), safe(notes)));
                    membersModel.addRow(new Object[]{name.trim(), safe(rel), safe(dob), safe(notes)});
                    refreshDashboard();
                },
                () -> {
                    int row = table.getSelectedRow();
                    if (row < 0) return;
                    if (confirmDelete("member")) {
                        store.members.remove(row);
                        membersModel.removeRow(row);
                        refreshDashboard();
                    }
                });
    }

    private JPanel buildMeasurementsPage() {
        measurementsModel = new DefaultTableModel(new String[]{"Member", "Measurement", "Value", "Unit", "Date", "Notes"}, 0);
        JTable table = new JTable(measurementsModel);
        return crudPage("Measurements", table,
                () -> {
                    String member = JOptionPane.showInputDialog(this, "Member Name:");
                    if (member == null || member.isBlank()) return;
                    String mName = JOptionPane.showInputDialog(this, "Measurement (Chest, Waist, Hip, Shoulder, Sleeve, Inseam, Neck, Height, Weight, Custom):");
                    String value = JOptionPane.showInputDialog(this, "Value:");
                    String unit = JOptionPane.showInputDialog(this, "Unit (cm / inch / kg):", store.defaultUnit);
                    String date = LocalDate.now().toString();
                    String notes = JOptionPane.showInputDialog(this, "Notes:");
                    store.measurements.add(new LocalStore.Measurement(member.trim(), safe(mName), safe(value), safe(unit), date, safe(notes)));
                    measurementsModel.addRow(new Object[]{member.trim(), safe(mName), safe(value), safe(unit), date, safe(notes)});
                    refreshDashboard();
                },
                () -> {
                    int row = table.getSelectedRow();
                    if (row < 0) return;
                    if (confirmDelete("measurement")) {
                        store.measurements.remove(row);
                        measurementsModel.removeRow(row);
                        refreshDashboard();
                    }
                });
    }

    private JPanel buildBrandsPage() {
        brandsModel = new DefaultTableModel(new String[]{"Brand Name", "Category", "Notes"}, 0);
        JTable table = new JTable(brandsModel);
        return crudPage("Brands", table,
                () -> {
                    String name = JOptionPane.showInputDialog(this, "Brand Name:");
                    if (name == null || name.isBlank()) return;
                    String cat = JOptionPane.showInputDialog(this, "Category:");
                    String notes = JOptionPane.showInputDialog(this, "Notes:");
                    store.brands.add(new LocalStore.Brand(name.trim(), safe(cat), safe(notes)));
                    brandsModel.addRow(new Object[]{name.trim(), safe(cat), safe(notes)});
                    refreshDashboard();
                },
                () -> {
                    int row = table.getSelectedRow();
                    if (row < 0) return;
                    if (confirmDelete("brand")) {
                        store.brands.remove(row);
                        brandsModel.removeRow(row);
                        refreshDashboard();
                    }
                });
    }

    private JPanel buildSizesPage() {
        sizesModel = new DefaultTableModel(new String[]{"Member", "Brand", "Clothing Type", "Size", "Measurement", "Date", "Notes"}, 0);
        JTable table = new JTable(sizesModel);
        return crudPage("Brand-wise Clothing Sizes (Member → Brand → Type → Size)", table,
                () -> {
                    String member = JOptionPane.showInputDialog(this, "Member Name:");
                    if (member == null || member.isBlank()) return;
                    String brand = JOptionPane.showInputDialog(this, "Brand:");
                    String type = JOptionPane.showInputDialog(this, "Clothing Type:");
                    String size = JOptionPane.showInputDialog(this, "Size (XS, S, M, L, XL, XXL, or Custom):");
                    String meas = JOptionPane.showInputDialog(this, "Measurement (optional):");
                    String date = LocalDate.now().toString();
                    String notes = JOptionPane.showInputDialog(this, "Notes:");
                    store.sizes.add(new LocalStore.SizeEntry(member.trim(), safe(brand), safe(type), safe(size), safe(meas), date, safe(notes)));
                    sizesModel.addRow(new Object[]{member.trim(), safe(brand), safe(type), safe(size), safe(meas), date, safe(notes)});
                },
                () -> {
                    int row = table.getSelectedRow();
                    if (row < 0) return;
                    if (confirmDelete("brand size")) {
                        store.sizes.remove(row);
                        sizesModel.removeRow(row);
                    }
                });
    }

    private JPanel buildPurchasesPage() {
        purchasesModel = new DefaultTableModel(new String[]{"Member", "Brand", "Item", "Size", "Price", "Date", "Notes"}, 0);
        JTable table = new JTable(purchasesModel);
        return crudPage("Purchase History", table,
                () -> {
                    String member = JOptionPane.showInputDialog(this, "Member Name:");
                    if (member == null || member.isBlank()) return;
                    String brand = JOptionPane.showInputDialog(this, "Brand:");
                    String item = JOptionPane.showInputDialog(this, "Clothing Item:");
                    String size = JOptionPane.showInputDialog(this, "Size:");
                    String price = JOptionPane.showInputDialog(this, "Price:");
                    String date = LocalDate.now().toString();
                    String notes = JOptionPane.showInputDialog(this, "Notes:");
                    store.purchases.add(new LocalStore.Purchase(member.trim(), safe(brand), safe(item), safe(size), safe(price), date, safe(notes)));
                    purchasesModel.addRow(new Object[]{member.trim(), safe(brand), safe(item), safe(size), safe(price), date, safe(notes)});
                    refreshDashboard();
                },
                () -> {
                    int row = table.getSelectedRow();
                    if (row < 0) return;
                    if (confirmDelete("purchase")) {
                        store.purchases.remove(row);
                        purchasesModel.removeRow(row);
                        refreshDashboard();
                    }
                });
    }

    private JPanel crudPage(String heading, JTable table, Runnable onAdd, Runnable onDelete) {
        JPanel page = new JPanel(new BorderLayout(12, 12));
        page.setBackground(Theme.CREAM);
        page.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.CREAM);
        top.add(Theme.heading(heading), BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(Theme.CREAM);
        JButton addBtn = Theme.primaryButton("+ Add");
        JButton delBtn = Theme.dangerButton("Delete Selected");
        addBtn.addActionListener(e -> onAdd.run());
        delBtn.addActionListener(e -> onDelete.run());
        actions.add(addBtn);
        actions.add(delBtn);
        top.add(actions, BorderLayout.EAST);

        table.setRowHeight(28);
        table.setFont(Theme.FONT_BODY);
        page.add(top, BorderLayout.NORTH);
        page.add(new JScrollPane(table), BorderLayout.CENTER);
        return page;
    }

    private JPanel buildSettingsPage() {
        JPanel page = new JPanel(new BorderLayout(12, 12));
        page.setBackground(Theme.CREAM);
        page.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        page.add(Theme.heading("Settings"), BorderLayout.NORTH);

        JPanel card = new JPanel(new GridLayout(6, 1, 10, 10));
        card.setBackground(Theme.WHITE);
        card.setBorder(Theme.cardBorder());

        JButton profileBtn = Theme.secondaryButton("View / Edit Profile");
        profileBtn.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Full Name:", api.getUserName());
            if (name == null || name.isBlank()) return;
            String mobile = JOptionPane.showInputDialog(this, "Mobile:", api.getUserMobile());
            ApiClient.ApiResult res = api.updateProfile(name.trim(), safe(mobile));
            JOptionPane.showMessageDialog(this, res.message, "Profile", JOptionPane.INFORMATION_MESSAGE);
            refreshDashboard();
        });

        JComboBox<String> unitBox = new JComboBox<>(new String[]{"cm", "inch"});
        unitBox.addActionListener(e -> store.defaultUnit = String.valueOf(unitBox.getSelectedItem()));
        JPanel unitRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        unitRow.setBackground(Theme.WHITE);
        unitRow.add(new JLabel("Default Measurement Unit: "));
        unitRow.add(unitBox);

        JCheckBox notifBox = new JCheckBox("Enable Notifications", true);
        notifBox.setBackground(Theme.WHITE);
        notifBox.addActionListener(e -> store.notificationsEnabled = notifBox.isSelected());

        JButton privacyBtn = Theme.secondaryButton("Privacy & Security Info");
        privacyBtn.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "• User data isolated via user_id foreign keys.\n• PBKDF2-HMAC-SHA256 salted password hashing.\n• Server-side token revocation on logout.",
                "Privacy & Security", JOptionPane.INFORMATION_MESSAGE));

        JButton logoutBtn = Theme.navyButton("Logout");
        logoutBtn.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                api.logout();
                rootLayout.show(rootPanel, "LOGIN");
            }
        });

        JButton deleteBtn = Theme.dangerButton("Delete Account Permanently");
        deleteBtn.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this,
                    "WARNING: This will permanently delete your account and all saved data. Continue?",
                    "Delete Account", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok == JOptionPane.YES_OPTION) {
                api.deleteAccount();
                store.clearAll();
                membersModel.setRowCount(0);
                measurementsModel.setRowCount(0);
                brandsModel.setRowCount(0);
                sizesModel.setRowCount(0);
                purchasesModel.setRowCount(0);
                rootLayout.show(rootPanel, "LOGIN");
            }
        });

        card.add(profileBtn);
        card.add(unitRow);
        card.add(notifBox);
        card.add(privacyBtn);
        card.add(logoutBtn);
        card.add(deleteBtn);

        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private boolean confirmDelete(String label) {
        int res = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this " + label + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return res == JOptionPane.YES_OPTION;
    }

    private static String safe(String s) {
        return s == null ? "" : s.trim();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FamilyGridDesktopApp().setVisible(true));
    }
}
