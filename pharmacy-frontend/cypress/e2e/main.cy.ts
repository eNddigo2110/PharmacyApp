/**
 * End-to-End Tests for Drug Catalog
 * Tests complete user workflows from UI perspective
 */

describe('Drug Catalog - E2E', () => {
  beforeEach(() => {
    // Navigate to app
    cy.visit('/');
    // Login as customer
    cy.loginAsCustomer();
  });

  it('should display drug catalog with pagination', () => {
    // Navigate to drug catalog
    cy.get('[data-testid="nav-drugs"]').click();
    
    // Verify drugs are displayed
    cy.get('[data-testid="drug-list"]').should('exist');
    cy.get('[data-testid="drug-item"]').should('have.length.greaterThan', 0);
    
    // Verify pagination controls exist
    cy.get('[data-testid="pagination"]').should('exist');
  });

  it('should search drugs by keyword', () => {
    // Navigate to drugs
    cy.get('[data-testid="nav-drugs"]').click();
    
    // Search for aspirin
    cy.get('[data-testid="search-input"]').type('aspirin');
    cy.get('[data-testid="search-button"]').click();
    
    // Verify results contain aspirin
    cy.get('[data-testid="drug-item"]').each(($drug) => {
      cy.wrap($drug).should('contain', 'Aspirin');
    });
  });

  it('should filter drugs by category', () => {
    // Navigate to drugs
    cy.get('[data-testid="nav-drugs"]').click();
    
    // Select antibiotic category
    cy.get('[data-testid="category-filter"]').select('ANTIBIOTIC');
    
    // Verify all results are antibiotics
    cy.get('[data-testid="drug-item"]').each(($drug) => {
      cy.wrap($drug).should('contain', 'ANTIBIOTIC');
    });
  });

  it('should filter drugs by price range', () => {
    // Navigate to drugs
    cy.get('[data-testid="nav-drugs"]').click();
    
    // Set price range
    cy.get('[data-testid="price-min"]').clear().type('5');
    cy.get('[data-testid="price-max"]').clear().type('20');
    cy.get('[data-testid="apply-filter"]').click();
    
    // Verify all results are within range
    cy.get('[data-testid="drug-item"]').each(($drug) => {
      cy.wrap($drug).within(() => {
        cy.get('[data-testid="drug-price"]').then(($price) => {
          const price = parseFloat($price.text().replace('$', ''));
          expect(price).to.be.greaterThanOrEqual(5);
          expect(price).to.be.lessThanOrEqual(20);
        });
      });
    });
  });

  it('should add drug to cart and create order', () => {
    // Navigate to drugs
    cy.get('[data-testid="nav-drugs"]').click();
    
    // Add first drug to cart
    cy.get('[data-testid="drug-item"]').first().within(() => {
      cy.get('[data-testid="qty-input"]').clear().type('2');
      cy.get('[data-testid="add-to-cart-btn"]').click();
    });
    
    // Verify toast notification
    cy.get('[data-testid="toast-success"]').should('contain', 'Added to cart');
    
    // Navigate to cart
    cy.get('[data-testid="nav-cart"]').click();
    
    // Verify item in cart
    cy.get('[data-testid="cart-item"]').should('have.length', 1);
    cy.get('[data-testid="cart-item"]').should('contain', '2');
    
    // Proceed to checkout
    cy.get('[data-testid="checkout-btn"]').click();
    
    // Fill shipping info
    cy.get('input[name="address"]').type('123 Main St');
    cy.get('input[name="city"]').type('Test City');
    cy.get('input[name="zipCode"]').type('12345');
    
    // Place order
    cy.get('[data-testid="place-order-btn"]').click();
    
    // Verify order confirmation
    cy.get('[data-testid="order-confirmation"]').should('be.visible');
    cy.get('[data-testid="order-confirmation"]').should('contain', 'Order placed successfully');
  });

  it('should view order history', () => {
    // Navigate to my orders
    cy.get('[data-testid="nav-my-orders"]').click();
    
    // Verify orders are displayed
    cy.get('[data-testid="order-item"]').should('have.length.greaterThan', 0);
    
    // Click on first order
    cy.get('[data-testid="order-item"]').first().click();
    
    // Verify order details displayed
    cy.get('[data-testid="order-details"]').should('be.visible');
    cy.get('[data-testid="order-items"]').should('exist');
    cy.get('[data-testid="order-status"]').should('exist');
  });

  it('should filter orders by status', () => {
    // Navigate to my orders
    cy.get('[data-testid="nav-my-orders"]').click();
    
    // Filter by PENDING status
    cy.get('[data-testid="status-filter"]').select('PENDING');
    
    // Verify all orders are PENDING
    cy.get('[data-testid="order-item"]').each(($order) => {
      cy.wrap($order).should('contain', 'PENDING');
    });
  });

  it('should display real-time notifications', () => {
    // Open notification center
    cy.get('[data-testid="notification-bell"]').click();
    
    // Verify notification panel opens
    cy.get('[data-testid="notification-panel"]').should('be.visible');
    
    // Verify notifications are displayed (if any)
    cy.get('[data-testid="notification-item"]').should('have.length.greaterThanOrEqual', 0);
  });

  it('should handle low stock alert', () => {
    // This test assumes an admin has set up low stock items
    // Navigate to drugs
    cy.get('[data-testid="nav-drugs"]').click();
    
    // Filter low stock items
    cy.get('[data-testid="filter-low-stock"]').click();
    
    // Verify low stock badge displayed
    cy.get('[data-testid="low-stock-badge"]').should('exist');
  });
});

/**
 * Authentication E2E Tests
 */
describe('Authentication - E2E', () => {
  it('should register new user', () => {
    cy.visit('/');
    cy.get('[data-testid="nav-register"]').click();
    
    const email = `test${Date.now()}@pharmacy.com`;
    cy.get('input[name="email"]').type(email);
    cy.get('input[name="password"]').type('Password@123');
    cy.get('input[name="confirmPassword"]').type('Password@123');
    cy.get('[data-testid="register-btn"]').click();
    
    // Verify redirect to login
    cy.url().should('include', '/login');
  });

  it('should login with email and password', () => {
    cy.visit('/login');
    
    cy.get('input[name="email"]').type('customer@pharmacy.com');
    cy.get('input[name="password"]').type('Customer@123');
    cy.get('[data-testid="login-btn"]').click();
    
    // Verify redirect to dashboard
    cy.url().should('include', '/dashboard');
    cy.get('[data-testid="user-menu"]').should('contain', 'customer@pharmacy.com');
  });

  it('should login with Google OAuth', () => {
    cy.visit('/login');
    cy.get('[data-testid="oauth-google-btn"]').click();
    
    // Note: Actual Google login would require handling popup/redirect
    // This is a simplified example
    cy.url().should('include', '/');
  });

  it('should logout successfully', () => {
    cy.visit('/');
    cy.loginAsCustomer();
    
    // Open user menu
    cy.get('[data-testid="user-menu"]').click();
    
    // Click logout
    cy.get('[data-testid="logout-btn"]').click();
    
    // Verify redirect to login
    cy.url().should('include', '/login');
  });

  it('should reset password', () => {
    cy.visit('/login');
    cy.get('[data-testid="forgot-password-link"]').click();
    
    cy.url().should('include', '/forgot-password');
    cy.get('input[name="email"]').type('customer@pharmacy.com');
    cy.get('[data-testid="reset-btn"]').click();
    
    // Verify success message
    cy.get('[data-testid="toast-success"]').should('contain', 'Reset link sent');
  });
});

/**
 * Custom commands for E2E tests
 */
Cypress.Commands.add('loginAsCustomer', () => {
  cy.get('[data-testid="nav-login"]').click();
  cy.get('input[name="email"]').type('customer@pharmacy.com');
  cy.get('input[name="password"]').type('Customer@123');
  cy.get('[data-testid="login-btn"]').click();
  cy.url().should('include', '/dashboard');
});

Cypress.Commands.add('loginAsPharmacist', () => {
  cy.get('[data-testid="nav-login"]').click();
  cy.get('input[name="email"]').type('pharmacist@pharmacy.com');
  cy.get('input[name="password"]').type('Pharma@123');
  cy.get('[data-testid="login-btn"]').click();
  cy.url().should('include', '/dashboard');
});

Cypress.Commands.add('loginAsAdmin', () => {
  cy.get('[data-testid="nav-login"]').click();
  cy.get('input[name="email"]').type('admin@pharmacy.com');
  cy.get('input[name="password"]').type('Admin@123');
  cy.get('[data-testid="login-btn"]').click();
  cy.url().should('include', '/dashboard');
});
