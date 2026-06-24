package com.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CafeViewModel(private val repository: CafeRepository) : ViewModel() {

    val allCustomers: StateFlow<List<Customer>> = repository.allCustomers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<CustomerTransaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allExpenses: StateFlow<List<Expense>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun insertCustomer(name: String, phone: String, description: String) {
        viewModelScope.launch {
            repository.insertCustomer(Customer(name = name, phone = phone, description = description))
        }
    }
    
    fun updateCustomer(customer: Customer) {
        viewModelScope.launch {
            repository.updateCustomer(customer)
        }
    }
    
    fun deleteCustomer(customer: Customer) {
        viewModelScope.launch {
            repository.deleteCustomer(customer)
        }
    }

    fun getCustomer(id: Int): Flow<Customer?> = repository.getCustomer(id)
    
    fun getTransactionsForCustomer(id: Int): Flow<List<CustomerTransaction>> = repository.getTransactionsForCustomer(id)

    fun insertTransaction(customerId: Int, amount: Long, type: TransactionType, dateString: String, description: String) {
        viewModelScope.launch {
            repository.insertTransaction(
                CustomerTransaction(
                    customerId = customerId,
                    amount = amount,
                    type = type,
                    dateString = dateString,
                    description = description
                )
            )
        }
    }
    
    fun insertExpense(amount: Long, title: String, dateString: String) {
        viewModelScope.launch {
            repository.insertExpense(Expense(amount = amount, title = title, dateString = dateString))
        }
    }
    
    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }
}

class CafeViewModelFactory(private val repository: CafeRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CafeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CafeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
