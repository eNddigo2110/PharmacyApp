import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { jest } from '@jest/globals';
import React from 'react';

/**
 * Example component test for DrugList
 * Tests component rendering, user interactions, and state changes
 */

// Mock component for testing
interface Drug {
  id: number;
  name: string;
  price: number;
  stock: number;
  category: string;
}

interface DrugListProps {
  drugs: Drug[];
  isLoading?: boolean;
  error?: string;
  onDrugClick?: (drug: Drug) => void;
}

const DrugList: React.FC<DrugListProps> = ({ 
  drugs, 
  isLoading = false, 
  error, 
  onDrugClick 
}) => {
  if (isLoading) {
    return <div data-testid="loading-spinner">Loading...</div>;
  }

  if (error) {
    return <div data-testid="error-message">{error}</div>;
  }

  if (drugs.length === 0) {
    return <div data-testid="empty-message">No drugs found</div>;
  }

  return (
    <div data-testid="drug-list">
      {drugs.map((drug) => (
        <div 
          key={drug.id} 
          data-testid={`drug-item-${drug.id}`}
          onClick={() => onDrugClick?.(drug)}
          style={{ cursor: 'pointer' }}
        >
          <h3>{drug.name}</h3>
          <p data-testid="drug-price">${drug.price.toFixed(2)}</p>
          <p>{drug.category}</p>
          <p>Stock: {drug.stock}</p>
        </div>
      ))}
    </div>
  );
};

describe('DrugList Component', () => {
  const mockDrugs: Drug[] = [
    { 
      id: 1, 
      name: 'Aspirin', 
      price: 5.99, 
      stock: 100, 
      category: 'PAINKILLER' 
    },
    { 
      id: 2, 
      name: 'Amoxicillin', 
      price: 15.99, 
      stock: 50, 
      category: 'ANTIBIOTIC' 
    },
  ];

  test('renders drug list with items', () => {
    render(<DrugList drugs={mockDrugs} />);
    
    expect(screen.getByTestId('drug-list')).toBeInTheDocument();
    expect(screen.getByText('Aspirin')).toBeInTheDocument();
    expect(screen.getByText('Amoxicillin')).toBeInTheDocument();
  });

  test('displays correct price for each drug', () => {
    render(<DrugList drugs={mockDrugs} />);
    
    expect(screen.getByText('$5.99')).toBeInTheDocument();
    expect(screen.getByText('$15.99')).toBeInTheDocument();
  });

  test('displays loading spinner when isLoading is true', () => {
    render(<DrugList drugs={[]} isLoading={true} />);
    
    expect(screen.getByTestId('loading-spinner')).toBeInTheDocument();
    expect(screen.queryByTestId('drug-list')).not.toBeInTheDocument();
  });

  test('displays error message when error prop is provided', () => {
    const errorMessage = 'Failed to load drugs';
    render(<DrugList drugs={[]} error={errorMessage} />);
    
    expect(screen.getByTestId('error-message')).toBeInTheDocument();
    expect(screen.getByText(errorMessage)).toBeInTheDocument();
  });

  test('displays empty message when no drugs provided', () => {
    render(<DrugList drugs={[]} />);
    
    expect(screen.getByTestId('empty-message')).toBeInTheDocument();
  });

  test('calls onClick callback when drug is clicked', async () => {
    const handleClick = jest.fn();
    const user = userEvent.setup();
    
    render(<DrugList drugs={mockDrugs} onDrugClick={handleClick} />);
    
    const aspirinItem = screen.getByTestId('drug-item-1');
    await user.click(aspirinItem);
    
    expect(handleClick).toHaveBeenCalledWith(mockDrugs[0]);
    expect(handleClick).toHaveBeenCalledTimes(1);
  });

  test('displays stock information correctly', () => {
    render(<DrugList drugs={mockDrugs} />);
    
    expect(screen.getByText('Stock: 100')).toBeInTheDocument();
    expect(screen.getByText('Stock: 50')).toBeInTheDocument();
  });

  test('displays category information correctly', () => {
    render(<DrugList drugs={mockDrugs} />);
    
    expect(screen.getByText('PAINKILLER')).toBeInTheDocument();
    expect(screen.getByText('ANTIBIOTIC')).toBeInTheDocument();
  });

  test('renders correct number of items', () => {
    render(<DrugList drugs={mockDrugs} />);
    
    const items = screen.getAllByTestId(/drug-item-/);
    expect(items).toHaveLength(2);
  });

  test('updates when drugs prop changes', () => {
    const { rerender } = render(<DrugList drugs={mockDrugs} />);
    
    expect(screen.getByText('Aspirin')).toBeInTheDocument();
    expect(screen.getAllByTestId(/drug-item-/)).toHaveLength(2);
    
    const newDrugs = [mockDrugs[0]];
    rerender(<DrugList drugs={newDrugs} />);
    
    expect(screen.getByText('Aspirin')).toBeInTheDocument();
    expect(screen.queryByText('Amoxicillin')).not.toBeInTheDocument();
    expect(screen.getAllByTestId(/drug-item-/)).toHaveLength(1);
  });
});

/**
 * Example hook test for useAuth
 * Tests hook state and side effects
 */

import { renderHook, act } from '@testing-library/react';

interface User {
  id: number;
  email: string;
  role: string;
}

interface UseAuthReturn {
  user: User | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  login: (email: string, password: string) => Promise<void>;
  logout: () => void;
  error: string | null;
}

// Mock hook for testing
const useAuth = (): UseAuthReturn => {
  const [user, setUser] = React.useState<User | null>(null);
  const [isLoading, setIsLoading] = React.useState(false);
  const [error, setError] = React.useState<string | null>(null);

  const login = async (email: string, password: string) => {
    setIsLoading(true);
    try {
      // Simulate API call
      await new Promise(resolve => setTimeout(resolve, 100));
      setUser({ id: 1, email, role: 'CUSTOMER' });
      setError(null);
    } catch (err) {
      setError('Login failed');
    } finally {
      setIsLoading(false);
    }
  };

  const logout = () => {
    setUser(null);
    setError(null);
  };

  return {
    user,
    isAuthenticated: user !== null,
    isLoading,
    login,
    logout,
    error,
  };
};

describe('useAuth Hook', () => {
  test('initial state is unauthenticated', () => {
    const { result } = renderHook(() => useAuth());
    
    expect(result.current.isAuthenticated).toBe(false);
    expect(result.current.user).toBeNull();
    expect(result.current.isLoading).toBe(false);
    expect(result.current.error).toBeNull();
  });

  test('login sets user and isAuthenticated', async () => {
    const { result } = renderHook(() => useAuth());
    
    await act(async () => {
      await result.current.login('test@example.com', 'password123');
    });
    
    expect(result.current.isAuthenticated).toBe(true);
    expect(result.current.user).toEqual({
      id: 1,
      email: 'test@example.com',
      role: 'CUSTOMER',
    });
    expect(result.current.error).toBeNull();
  });

  test('logout clears user', async () => {
    const { result } = renderHook(() => useAuth());
    
    // First login
    await act(async () => {
      await result.current.login('test@example.com', 'password123');
    });
    
    expect(result.current.isAuthenticated).toBe(true);
    
    // Then logout
    act(() => {
      result.current.logout();
    });
    
    expect(result.current.isAuthenticated).toBe(false);
    expect(result.current.user).toBeNull();
  });

  test('sets isLoading during login', async () => {
    const { result } = renderHook(() => useAuth());
    
    expect(result.current.isLoading).toBe(false);
    
    act(() => {
      result.current.login('test@example.com', 'password123');
    });
    
    expect(result.current.isLoading).toBe(true);
    
    await waitFor(() => {
      expect(result.current.isLoading).toBe(false);
    });
  });
});
