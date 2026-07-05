package com.example.services.database.users

class UserAlreadyExistsException(username: String) :
    Exception("User '$username' already exists")
