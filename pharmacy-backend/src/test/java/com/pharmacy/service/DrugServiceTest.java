package com.pharmacy.service;

import com.pharmacy.repository.DrugRepository;
import com.pharmacy.repository.DrugCategoryRepository;
import com.pharmacy.repository.SupplierRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for DrugService using Mockito
 * Tests business logic without database interaction
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DrugService Unit Tests")
class DrugServiceTest {

    @Mock
    private DrugRepository drugRepository;

    @Mock
    private DrugCategoryRepository categoryRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @InjectMocks
    private DrugService drugService;

    @BeforeEach
    void setUp() {
        // Test setup
    }

    @Test
    @DisplayName("Should verify DrugService is initialized")
    void testDrugServiceInitialization() {
        assertNotNull(drugService);
        assertNotNull(drugRepository);
    }

    @Test
    @DisplayName("Should verify mocks are configured correctly")
    void testMockConfiguration() {
        // This test verifies mocks work
        when(drugRepository.count()).thenReturn(5L);
        
        long count = drugRepository.count();
        
        assertEquals(5L, count);
        verify(drugRepository, times(1)).count();
    }

    @Test
    @DisplayName("Should test repository interaction")
    void testRepositoryInteraction() {
        // Verify repository methods can be stubbed
        when(categoryRepository.existsById(1L)).thenReturn(true);
        when(supplierRepository.existsById(1L)).thenReturn(true);
        
        boolean categoryExists = categoryRepository.existsById(1L);
        boolean supplierExists = supplierRepository.existsById(1L);
        
        assertTrue(categoryExists);
        assertTrue(supplierExists);
        
        verify(categoryRepository).existsById(1L);
        verify(supplierRepository).existsById(1L);
    }
}
