(function() {
  'use strict';

  var runtimeConfig = window.APP_CONFIG || {};

  angular.module('smartCanteenApp')
    .constant('API_CONFIG', {
      BASE_URL: runtimeConfig.API_BASE_URL || 'http://localhost:8080/api',
      USE_MOCK: angular.isDefined(runtimeConfig.USE_MOCK) ? runtimeConfig.USE_MOCK : true
    })
    .factory('ApiService', ['$http', '$q', 'API_CONFIG', function($http, $q, API_CONFIG) {
      
      // Default Initial Mock Data
      var mockFoods = [
        // Veg Items
        {
          id: 1,
          name: 'Veg Sandwich',
          description: 'Fresh tomatoes, cucumber, mint chutney & toasted multi-grain bread',
          price: 60.00,
          imageUrl: 'https://images.unsplash.com/photo-1528735602780-2552fd46c7af?w=500&auto=format&fit=crop&q=60',
          categoryId: 1,
          categoryName: 'Breakfast',
          foodType: 'VEG',
          isAvailable: true,
          preparationTimeMinutes: 10
        },
        {
          id: 2,
          name: 'Paneer Sandwich',
          description: 'Spiced grilled cottage cheese with crisp lettuce and herb sauce',
          price: 85.00,
          imageUrl: 'https://images.unsplash.com/photo-1550547660-d9450f859349?w=500&auto=format&fit=crop&q=60',
          categoryId: 1,
          categoryName: 'Breakfast',
          foodType: 'VEG',
          isAvailable: true,
          preparationTimeMinutes: 12
        },
        {
          id: 3,
          name: 'Veg Burger',
          description: 'Crispy spiced potato & corn patty with fresh lettuce and mayo',
          price: 90.00,
          imageUrl: 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=500&auto=format&fit=crop&q=60',
          categoryId: 3,
          categoryName: 'Snacks',
          foodType: 'VEG',
          isAvailable: true,
          preparationTimeMinutes: 15
        },
        {
          id: 4,
          name: 'Masala Dosa',
          description: 'Crispy fermented crepe served with potato masala, sambar & coconut chutney',
          price: 75.00,
          imageUrl: 'https://images.unsplash.com/photo-1668236543090-82eba5ee5976?w=500&auto=format&fit=crop&q=60',
          categoryId: 1,
          categoryName: 'Breakfast',
          foodType: 'VEG',
          isAvailable: true,
          preparationTimeMinutes: 12
        },
        {
          id: 5,
          name: 'Paneer Roll',
          description: 'Marinated paneer cubes wrapped in layered whole-wheat paratha',
          price: 110.00,
          imageUrl: 'https://images.unsplash.com/photo-1626777552726-4a6b54c97e46?w=500&auto=format&fit=crop&q=60',
          categoryId: 3,
          categoryName: 'Snacks',
          foodType: 'VEG',
          isAvailable: true,
          preparationTimeMinutes: 15
        },
        {
          id: 6,
          name: 'Veg Biryani',
          description: 'Aromatic long-grain basmati rice cooked with fresh seasonal veggies & whole spices',
          price: 140.00,
          imageUrl: 'https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=500&auto=format&fit=crop&q=60',
          categoryId: 2,
          categoryName: 'Lunch',
          foodType: 'VEG',
          isAvailable: true,
          preparationTimeMinutes: 20
        },
        {
          id: 7,
          name: 'French Fries',
          description: 'Golden crispy salted potatoes served with tangy garlic tomato ketchup',
          price: 70.00,
          imageUrl: 'https://images.unsplash.com/photo-1576107232684-1279f3908594?w=500&auto=format&fit=crop&q=60',
          categoryId: 3,
          categoryName: 'Snacks',
          foodType: 'VEG',
          isAvailable: true,
          preparationTimeMinutes: 8
        },
        // Non-Veg Items
        {
          id: 8,
          name: 'Chicken Sandwich',
          description: 'Succulent shredded chicken with pepper mayo in toasted bread',
          price: 95.00,
          imageUrl: 'https://images.unsplash.com/photo-1604908176997-125f25cc6f3d?w=500&auto=format&fit=crop&q=60',
          categoryId: 1,
          categoryName: 'Breakfast',
          foodType: 'NON_VEG',
          isAvailable: true,
          preparationTimeMinutes: 12
        },
        {
          id: 9,
          name: 'Chicken Burger',
          description: 'Crisp fried chicken breast fillet with caramelized onions & secret canteen sauce',
          price: 130.00,
          imageUrl: 'https://images.unsplash.com/photo-1572802419224-296b0aeee0d9?w=500&auto=format&fit=crop&q=60',
          categoryId: 3,
          categoryName: 'Snacks',
          foodType: 'NON_VEG',
          isAvailable: true,
          preparationTimeMinutes: 15
        },
        {
          id: 10,
          name: 'Egg Roll',
          description: 'Double beaten eggs cooked over flaky paratha with crunchy onion relish',
          price: 80.00,
          imageUrl: 'https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500&auto=format&fit=crop&q=60',
          categoryId: 3,
          categoryName: 'Snacks',
          foodType: 'NON_VEG',
          isAvailable: true,
          preparationTimeMinutes: 10
        },
        {
          id: 11,
          name: 'Chicken Biryani',
          description: 'Traditional Dum Biryani with tender marinated chicken pieces, raita & salan',
          price: 180.00,
          imageUrl: 'https://images.unsplash.com/photo-1633945274405-b6c8069047b0?w=500&auto=format&fit=crop&q=60',
          categoryId: 2,
          categoryName: 'Lunch',
          foodType: 'NON_VEG',
          isAvailable: true,
          preparationTimeMinutes: 20
        },
        {
          id: 12,
          name: 'Chicken Wrap',
          description: 'Juicy roasted tandoori chicken tikka strips wrapped with pickled onions',
          price: 140.00,
          imageUrl: 'https://images.unsplash.com/photo-1626700051175-6818013e1d4f?w=500&auto=format&fit=crop&q=60',
          categoryId: 3,
          categoryName: 'Snacks',
          foodType: 'NON_VEG',
          isAvailable: true,
          preparationTimeMinutes: 15
        },
        {
          id: 13,
          name: 'Egg Dosa',
          description: 'Crispy South Indian dosa topped with spiced scrambled eggs and pepper',
          price: 85.00,
          imageUrl: 'https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500&auto=format&fit=crop&q=60',
          categoryId: 1,
          categoryName: 'Breakfast',
          foodType: 'NON_VEG',
          isAvailable: true,
          preparationTimeMinutes: 12
        },
        // Beverages & Combos
        {
          id: 14,
          name: 'Cold Coffee',
          description: 'Chilled whipped coffee with rich vanilla ice cream topping',
          price: 60.00,
          imageUrl: 'https://images.unsplash.com/photo-1517701604599-bb29b565090c?w=500&auto=format&fit=crop&q=60',
          categoryId: 4,
          categoryName: 'Beverages',
          foodType: 'VEG',
          isAvailable: true,
          preparationTimeMinutes: 5
        },
        {
          id: 15,
          name: 'Lemon Iced Tea',
          description: 'Freshly brewed iced black tea infused with mint and zesty lime',
          price: 50.00,
          imageUrl: 'https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=500&auto=format&fit=crop&q=60',
          categoryId: 4,
          categoryName: 'Beverages',
          foodType: 'VEG',
          isAvailable: true,
          preparationTimeMinutes: 5
        },
        {
          id: 16,
          name: 'Deluxe Veg Combo',
          description: 'Veg Biryani + French Fries + Cold Drink can',
          price: 220.00,
          imageUrl: 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=500&auto=format&fit=crop&q=60',
          categoryId: 5,
          categoryName: 'Combos',
          foodType: 'VEG',
          isAvailable: true,
          preparationTimeMinutes: 15
        },
        {
          id: 17,
          name: 'Chicken Feast Combo',
          description: 'Chicken Biryani + Chicken Burger + Lemon Iced Tea',
          price: 320.00,
          imageUrl: 'https://images.unsplash.com/photo-1555939594-58d7cb561ad1?w=500&auto=format&fit=crop&q=60',
          categoryId: 5,
          categoryName: 'Combos',
          foodType: 'NON_VEG',
          isAvailable: true,
          preparationTimeMinutes: 20
        }
      ];

      // Save/Load in LocalStorage to persist changes in mock mode
      var storedFoods = localStorage.getItem('smartcanteen_mock_foods');
      if (storedFoods) {
        try { mockFoods = JSON.parse(storedFoods); } catch(e){}
      } else {
        localStorage.setItem('smartcanteen_mock_foods', JSON.stringify(mockFoods));
      }

      var mockCategories = [
        { id: 1, name: 'Breakfast', description: 'Morning delights' },
        { id: 2, name: 'Lunch', description: 'Hearty full meals' },
        { id: 3, name: 'Snacks', description: 'Crispy quick bites' },
        { id: 4, name: 'Beverages', description: 'Coolers and tea/coffee' },
        { id: 5, name: 'Combos', description: 'Budget value packs' }
      ];

      var mockOrders = [
        {
          id: 101,
          orderNumber: 'ORD-982401',
          studentId: 1,
          studentName: 'Aashika Pandey',
          studentEmail: 'student@canteen.com',
          totalAmount: 199.50,
          pickupTime: '12:30 PM',
          orderDate: new Date(Date.now() - 3600000).toISOString(),
          orderStatus: 'PREPARING',
          specialInstructions: 'Please pack napkins and extra green chutney',
          items: [
            { id: 1, foodItemId: 6, foodName: 'Veg Biryani', unitPrice: 140.00, quantity: 1, subtotal: 140.00 },
            { id: 2, foodItemId: 15, foodName: 'Lemon Iced Tea', unitPrice: 50.00, quantity: 1, subtotal: 50.00 }
          ]
        },
        {
          id: 102,
          orderNumber: 'ORD-761234',
          studentId: 1,
          studentName: 'Aashika Pandey',
          studentEmail: 'student@canteen.com',
          totalAmount: 231.00,
          pickupTime: '1:15 PM',
          orderDate: new Date(Date.now() - 86400000).toISOString(),
          orderStatus: 'COMPLETED',
          specialInstructions: '',
          items: [
            { id: 3, foodItemId: 9, foodName: 'Chicken Burger', unitPrice: 130.00, quantity: 1, subtotal: 130.00 },
            { id: 4, foodItemId: 10, foodName: 'Egg Roll', unitPrice: 80.00, quantity: 1, subtotal: 80.00 }
          ]
        }
      ];

      var storedOrders = localStorage.getItem('smartcanteen_mock_orders');
      if (storedOrders) {
        try { mockOrders = JSON.parse(storedOrders); } catch(e){}
      } else {
        localStorage.setItem('smartcanteen_mock_orders', JSON.stringify(mockOrders));
      }

      function saveOrdersToStorage() {
        localStorage.setItem('smartcanteen_mock_orders', JSON.stringify(mockOrders));
      }

      function saveFoodsToStorage() {
        localStorage.setItem('smartcanteen_mock_foods', JSON.stringify(mockFoods));
      }

      return {
        // Food APIs
        getFoods: function(foodType, category, search) {
          if (!API_CONFIG.USE_MOCK) {
            var params = {};
            if (foodType) params.foodType = foodType;
            if (category) params.category = category;
            if (search) params.search = search;
            return $http.get(API_CONFIG.BASE_URL + '/foods', { params: params });
          }

          var deferred = $q.defer();
          var filtered = mockFoods.filter(function(item) {
            var matchesType = !foodType || foodType === 'ALL' || item.foodType === foodType;
            var matchesCat = !category || category === 'ALL' || (item.categoryName && item.categoryName.toLowerCase() === category.toLowerCase());
            var matchesSearch = !search || item.name.toLowerCase().indexOf(search.toLowerCase()) > -1 || (item.description && item.description.toLowerCase().indexOf(search.toLowerCase()) > -1);
            return matchesType && matchesCat && matchesSearch;
          });
          deferred.resolve({ data: { success: true, data: filtered } });
          return deferred.promise;
        },

        getFoodById: function(id) {
          if (!API_CONFIG.USE_MOCK) {
            return $http.get(API_CONFIG.BASE_URL + '/foods/' + id);
          }
          var deferred = $q.defer();
          var food = mockFoods.find(function(f) { return f.id == id; });
          if (food) {
            deferred.resolve({ data: { success: true, data: food } });
          } else {
            deferred.reject({ data: { success: false, message: 'Food not found' } });
          }
          return deferred.promise;
        },

        addFood: function(foodData) {
          if (!API_CONFIG.USE_MOCK) {
            return $http.post(API_CONFIG.BASE_URL + '/foods', foodData);
          }
          var deferred = $q.defer();
          foodData.id = Date.now();
          mockFoods.unshift(foodData);
          saveFoodsToStorage();
          deferred.resolve({ data: { success: true, data: foodData } });
          return deferred.promise;
        },

        updateFood: function(id, foodData) {
          if (!API_CONFIG.USE_MOCK) {
            return $http.put(API_CONFIG.BASE_URL + '/foods/' + id, foodData);
          }
          var deferred = $q.defer();
          var idx = mockFoods.findIndex(function(f) { return f.id == id; });
          if (idx > -1) {
            foodData.id = id;
            mockFoods[idx] = foodData;
            saveFoodsToStorage();
            deferred.resolve({ data: { success: true, data: foodData } });
          } else {
            deferred.reject({ data: { success: false, message: 'Not found' } });
          }
          return deferred.promise;
        },

        deleteFood: function(id) {
          if (!API_CONFIG.USE_MOCK) {
            return $http.delete(API_CONFIG.BASE_URL + '/foods/' + id);
          }
          var deferred = $q.defer();
          mockFoods = mockFoods.filter(function(f) { return f.id != id; });
          saveFoodsToStorage();
          deferred.resolve({ data: { success: true } });
          return deferred.promise;
        },

        updateAvailability: function(id, isAvailable) {
          if (!API_CONFIG.USE_MOCK) {
            return $http.patch(API_CONFIG.BASE_URL + '/foods/' + id + '/availability?isAvailable=' + isAvailable);
          }
          var deferred = $q.defer();
          var food = mockFoods.find(function(f) { return f.id == id; });
          if (food) {
            food.isAvailable = isAvailable;
            saveFoodsToStorage();
            deferred.resolve({ data: { success: true, data: food } });
          } else {
            deferred.reject({ data: { success: false, message: 'Food not found' } });
          }
          return deferred.promise;
        },

        getCategories: function() {
          if (!API_CONFIG.USE_MOCK) {
            return $http.get(API_CONFIG.BASE_URL + '/categories');
          }
          var deferred = $q.defer();
          deferred.resolve({ data: { success: true, data: mockCategories } });
          return deferred.promise;
        },

        // Backend Cart APIs
        getCart: function() {
          if (!API_CONFIG.USE_MOCK) {
            return $http.get(API_CONFIG.BASE_URL + '/cart');
          }
          var deferred = $q.defer();
          deferred.resolve({ data: { success: true, data: null } });
          return deferred.promise;
        },

        addItemToCart: function(foodItemId, quantity) {
          if (!API_CONFIG.USE_MOCK) {
            return $http.post(API_CONFIG.BASE_URL + '/cart/items', {
              foodItemId: foodItemId,
              quantity: quantity || 1
            });
          }
          var deferred = $q.defer();
          deferred.resolve({ data: { success: true } });
          return deferred.promise;
        },

        updateCartItemQuantity: function(foodItemId, quantity) {
          if (!API_CONFIG.USE_MOCK) {
            return $http.put(API_CONFIG.BASE_URL + '/cart/items/' + foodItemId + '?quantity=' + quantity);
          }
          var deferred = $q.defer();
          deferred.resolve({ data: { success: true } });
          return deferred.promise;
        },

        removeCartItem: function(foodItemId) {
          if (!API_CONFIG.USE_MOCK) {
            return $http.delete(API_CONFIG.BASE_URL + '/cart/items/' + foodItemId);
          }
          var deferred = $q.defer();
          deferred.resolve({ data: { success: true } });
          return deferred.promise;
        },

        clearBackendCart: function() {
          if (!API_CONFIG.USE_MOCK) {
            return $http.delete(API_CONFIG.BASE_URL + '/cart/clear');
          }
          var deferred = $q.defer();
          deferred.resolve({ data: { success: true } });
          return deferred.promise;
        },

        // Student Profile APIs
        getStudentProfile: function() {
          if (!API_CONFIG.USE_MOCK) {
            return $http.get(API_CONFIG.BASE_URL + '/students/profile');
          }
          var deferred = $q.defer();
          deferred.resolve({ data: { success: true } });
          return deferred.promise;
        },

        updateStudentProfile: function(profileData) {
          if (!API_CONFIG.USE_MOCK) {
            return $http.put(API_CONFIG.BASE_URL + '/students/profile', profileData);
          }
          var deferred = $q.defer();
          deferred.resolve({ data: { success: true, data: profileData } });
          return deferred.promise;
        },

        // Orders APIs
        placeOrder: function(orderPayload) {
          if (!API_CONFIG.USE_MOCK) {
            return $http.post(API_CONFIG.BASE_URL + '/orders/place', orderPayload);
          }
          var deferred = $q.defer();
          var newOrder = {
            id: Date.now(),
            orderNumber: 'ORD-' + Math.floor(100000 + Math.random() * 900000),
            studentId: orderPayload.studentId || 1,
            studentName: orderPayload.studentName || 'Student Demo',
            studentEmail: orderPayload.studentEmail || 'student@canteen.com',
            totalAmount: orderPayload.totalAmount,
            pickupTime: orderPayload.pickupTime || '15-20 Mins',
            orderDate: new Date().toISOString(),
            orderStatus: 'PENDING',
            specialInstructions: orderPayload.specialInstructions || '',
            items: orderPayload.items || []
          };
          mockOrders.unshift(newOrder);
          saveOrdersToStorage();
          deferred.resolve({ data: { success: true, data: newOrder } });
          return deferred.promise;
        },

        getMyOrders: function() {
          if (!API_CONFIG.USE_MOCK) {
            return $http.get(API_CONFIG.BASE_URL + '/orders/my-orders');
          }
          var deferred = $q.defer();
          deferred.resolve({ data: { success: true, data: mockOrders } });
          return deferred.promise;
        },

        getAllOrders: function(status) {
          if (!API_CONFIG.USE_MOCK) {
            var url = API_CONFIG.BASE_URL + '/orders' + (status ? '?status=' + status : '');
            return $http.get(url);
          }
          var deferred = $q.defer();
          var list = status ? mockOrders.filter(function(o) { return o.orderStatus === status; }) : mockOrders;
          deferred.resolve({ data: { success: true, data: list } });
          return deferred.promise;
        },

        getOrderByNumber: function(orderNumber) {
          if (!API_CONFIG.USE_MOCK) {
            return $http.get(API_CONFIG.BASE_URL + '/orders/number/' + orderNumber);
          }
          var deferred = $q.defer();
          var order = mockOrders.find(function(o) { return o.orderNumber === orderNumber; });
          if (order) {
            deferred.resolve({ data: { success: true, data: order } });
          } else {
            deferred.reject({ data: { success: false, message: 'Order not found' } });
          }
          return deferred.promise;
        },

        updateOrderStatus: function(orderId, status) {
          if (!API_CONFIG.USE_MOCK) {
            return $http.patch(API_CONFIG.BASE_URL + '/orders/' + orderId + '/status?status=' + status);
          }
          var deferred = $q.defer();
          var order = mockOrders.find(function(o) { return o.id == orderId; });
          if (order) {
            order.orderStatus = status;
            saveOrdersToStorage();
            deferred.resolve({ data: { success: true, data: order } });
          } else {
            deferred.reject({ data: { success: false, message: 'Order not found' } });
          }
          return deferred.promise;
        },

        // Admin Stats
        getDashboardStats: function() {
          if (!API_CONFIG.USE_MOCK) {
            return $http.get(API_CONFIG.BASE_URL + '/admin/dashboard');
          }
          var deferred = $q.defer();
          var totalRev = mockOrders.reduce(function(acc, o) {
            return o.orderStatus !== 'CANCELLED' ? acc + o.totalAmount : acc;
          }, 0);

          var stats = {
            totalStudents: 142,
            totalStaff: 8,
            totalOrders: mockOrders.length,
            pendingOrders: mockOrders.filter(function(o){ return o.orderStatus === 'PENDING'; }).length,
            preparingOrders: mockOrders.filter(function(o){ return o.orderStatus === 'PREPARING'; }).length,
            readyOrders: mockOrders.filter(function(o){ return o.orderStatus === 'READY_FOR_PICKUP'; }).length,
            completedOrders: mockOrders.filter(function(o){ return o.orderStatus === 'COMPLETED'; }).length,
            cancelledOrders: mockOrders.filter(function(o){ return o.orderStatus === 'CANCELLED'; }).length,
            totalRevenue: totalRev
          };
          deferred.resolve({ data: { success: true, data: stats } });
          return deferred.promise;
        },

        // User Management (Admin)
        getAllStudents: function() {
          if (!API_CONFIG.USE_MOCK) {
            return $http.get(API_CONFIG.BASE_URL + '/admin/students');
          }
          var deferred = $q.defer();
          var students = [
            { id: 1, fullName: 'Aashika Pandey', email: 'student@canteen.com', phone: '9876543210', rollNumber: 'STU-2024-889', department: 'Computer Science', semester: '6th Sem' },
            { id: 2, fullName: 'Rahul Sharma', email: 'rahul.s@canteen.com', phone: '9876543212', rollNumber: 'STU-2024-412', department: 'Mechanical Engg', semester: '4th Sem' },
            { id: 3, fullName: 'Priya Verma', email: 'priya.v@canteen.com', phone: '9876543213', rollNumber: 'STU-2024-105', department: 'Electrical Engg', semester: '2nd Sem' }
          ];
          deferred.resolve({ data: { success: true, data: students } });
          return deferred.promise;
        },

        getAllStaff: function() {
          if (!API_CONFIG.USE_MOCK) {
            return $http.get(API_CONFIG.BASE_URL + '/admin/staff');
          }
          var deferred = $q.defer();
          var staffList = [
            { id: 2, fullName: 'Ramesh Kumar', email: 'staff@canteen.com', phone: '9876543211', staffId: 'STF-001', designation: 'Head Chef' },
            { id: 4, fullName: 'Suresh Patel', email: 'suresh@canteen.com', phone: '9876543214', staffId: 'STF-002', designation: 'Counter Incharge' }
          ];
          deferred.resolve({ data: { success: true, data: staffList } });
          return deferred.promise;
        },

        addStaff: function(staffPayload) {
          if (!API_CONFIG.USE_MOCK) {
            return $http.post(API_CONFIG.BASE_URL + '/admin/staff', staffPayload);
          }
          var deferred = $q.defer();
          staffPayload.id = Date.now();
          deferred.resolve({ data: { success: true, data: staffPayload } });
          return deferred.promise;
        }
      };
    }]);

})();
