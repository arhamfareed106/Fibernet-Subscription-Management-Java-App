# Fibernet Subscription Management App

## Overview

The Fibernet Subscription Management App is a comprehensive mobile application designed to streamline the process of managing fiber internet subscriptions for both customers and administrators. Built with Java for Android, this app facilitates the entire subscription lifecycle from order placement to commission tracking.

## Key Features

### User Management
- **Registration & Authentication**: Secure user registration and login system with role-based access control
- **Role-based Access**: Different access levels for regular users and administrators
- **User Profiles**: Personal information management for both customers and staff

### Subscription Management
- **Multiple Plans**: Various fibernet subscription plans ranging from 27 OMR to 45 OMR
- **Plan Details**: Comprehensive information about each subscription plan including pricing and features
- **Order Processing**: Complete workflow for placing and managing subscription orders

### Order Management System
- **Order Creation**: Intuitive form for submitting new subscription orders
- **Order Tracking**: Real-time status updates (pending, active, approved, rejected)
- **Customer Information**: Capture and manage customer details (name, contact, address)
- **Order History**: View all past and current orders

### Administrative Dashboard
- **Order Monitoring**: Centralized view of all subscription orders
- **Order Approval**: Admins can approve, reject, or update order statuses
- **User Management**: View and manage registered users
- **Commission Tracking**: Monitor commissions earned on subscription sales

### Commission System
- **Automated Calculations**: Commission rates tied to subscription plan prices
- **Performance Tracking**: Track sales performance and earnings
- **Detailed Records**: Maintain records of all commission transactions

## Technical Architecture

### Database Structure
The app utilizes SQLite for local data storage with four main tables:
- **Users Table**: Stores user account information and roles
- **Orders Table**: Tracks subscription orders and their status
- **Plans Table**: Contains subscription plan details and commission rates
- **Commissions Table**: Records commission transactions

### Model Classes
- **User**: Handles user account data and authentication
- **Order**: Manages subscription order information
- **SubscriptionPlan**: Defines available fibernet plans and pricing
- **Commission**: Tracks commission calculations and payments

### Core Activities
- **MainActivity**: Splash screen that redirects to login
- **LoginActivity**: Secure authentication interface
- **RegistrationActivity**: User registration functionality
- **UserDashboardActivity**: Customer-facing dashboard for order management
- **AdminDashboardActivity**: Administrator control panel
- **OrderFormActivity**: Interface for creating new orders
- **OrderListActivity**: Displays lists of orders
- **OrderManagementActivity**: Admin controls for managing orders
- **UserListActivity**: Shows registered users (admin access)

## Business Logic

### Subscription Plans
The app offers various fibernet plans with different pricing tiers:
- Fibernet Home 27 OMR (2 OMR commission)
- Fibernet Home 28 OMR (2.5 OMR commission)
- Fibernet Home 30 OMR (3 OMR commission)
- Fibernet Home 35 OMR (3.5 OMR commission)
- Fibernet Home 40 OMR (4 OMR commission)
- Fibernet Home 45 OMR (4.5 OMR commission)

### Commission Structure
The app automatically calculates commissions based on subscription plan prices, incentivizing sales staff with appropriate commission rates tied to each plan.

## Security Features
- Password-protected user accounts
- Role-based access control
- Secure credential validation
- Data protection through SQLite encryption

## User Experience
- Clean, intuitive interface designed for easy navigation
- Responsive layouts for various device sizes
- Clear status indicators for order processing
- Smooth transitions between activities

## Target Audience
- **Internet Service Providers**: For managing customer subscriptions
- **Sales Staff**: For processing orders and earning commissions
- **Customers**: For placing and tracking subscription orders

## Installation
1. Clone or download the project
2. Open in Android Studio
3. Build and run on an emulator or physical device

## Technology Stack
- **Platform**: Android (API Level 21+)
- **Language**: Java
- **Database**: SQLite
- **UI Framework**: Android SDK with Material Design components

## Purpose
This application is designed to simplify the complex process of managing fiber internet subscriptions in Oman, providing a centralized platform for order management, user administration, and commission tracking in the competitive telecommunications market.