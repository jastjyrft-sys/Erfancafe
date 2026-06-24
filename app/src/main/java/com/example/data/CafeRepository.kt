package com.example.data

class CafeRepository(private val cafeDao: CafeDao) {
    val allCustomers = cafeDao.getAllCustomers()
    val allTransactions = cafeDao.getAllTransactions()
    val allExpenses = cafeDao.getAllExpenses()
    
    fun getCustomer(id: Int) = cafeDao.getCustomer(id)
    fun getTransactionsForCustomer(id: Int) = cafeDao.getTransactionsForCustomer(id)
    
    suspend fun insertCustomer(customer: Customer) = cafeDao.insertCustomer(customer)
    suspend fun updateCustomer(customer: Customer) = cafeDao.updateCustomer(customer)
    suspend fun deleteCustomer(customer: Customer) {
        cafeDao.deleteCustomer(customer)
        cafeDao.deleteAllTransactionsForCustomer(customer.id)
    }
    
    suspend fun insertTransaction(transaction: CustomerTransaction) = cafeDao.insertTransaction(transaction)
    
    suspend fun insertExpense(expense: Expense) = cafeDao.insertExpense(expense)
    suspend fun deleteExpense(expense: Expense) = cafeDao.deleteExpense(expense)
}
