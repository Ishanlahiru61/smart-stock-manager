Garment Stock Manager

Garment Stock Manager is an Android application module designed to simplify inventory management for garment businesses. It allows users to add new stock and retrieve existing inventory efficiently, combining manual input and modern OCR technology. The app communicates with a backend server using Retrofit, ensuring real-time synchronization of stock data.


Key Features

 Add Stock

                  Input stock details manually (item name, category, quantity, price, supplier, supplier country).  
                  Use the device camera to scan invoices or labels, with ML Kit OCR  automatically extracting text into stock fields.  
                  Confirm extracted data through a user-friendly dialog before submission.

 Retrieve Stock

          Fetch the current inventory from the backend server.  
          Display stock in a RecyclerView with filtering or searching capabilities.

Backend Integration

          Uses Retrofit to communicate with a REST API backend.  
          Handles network errors gracefully and provides user feedback.

  Data Validation

        Ensures valid quantity and price before submission.  
       Provides error messages and prevents invalid data entry.


Modern Android Practices

          ActivityResultContracts  for handling camera permissions and results.  
          ViewBinding for safer and cleaner UI code.  
           CameraX and  ML Kit. for OCR functionality.


This module is ideal for garment factories, retail stores, or warehouses that need a streamlined way to manage inventory, reduce manual data entry, and track stock efficiently.

  Technologies Used

              Android Studio (Kotlin)  
              ML Kit Text Recognition  
              CameraX  
              Retrofit & Gson 
              RecyclerView & ViewBinding  

Here’s a screenshot of the app:

![App Screenshot](app/assets/photostock1.png)
