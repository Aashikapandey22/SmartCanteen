(function() {
  'use strict';

  angular.module('smartCanteenApp')
    .controller('StaffDashboardController', ['$scope', '$location', '$rootScope', 'AuthService', 'ApiService', function($scope, $location, $rootScope, AuthService, ApiService) {
      if (!AuthService.isLoggedIn() || (!AuthService.hasRole('STAFF') && !AuthService.hasRole('ADMIN'))) {
        $location.path('/staff/login');
        return;
      }

      $scope.user = AuthService.getCurrentUser();
      $scope.activeTab = 'incoming'; // 'incoming', 'preparing', 'completed', 'inventory'
      $scope.incomingOrders = [];
      $scope.preparingOrders = [];
      $scope.completedOrders = [];
      $scope.foodsList = [];

      function loadOrders() {
        ApiService.getAllOrders('PENDING').then(function(res) {
          $scope.incomingOrders = res.data.data;
        });

        ApiService.getAllOrders('PREPARING').then(function(res) {
          $scope.preparingOrders = res.data.data;
        });

        ApiService.getAllOrders('COMPLETED').then(function(res) {
          $scope.completedOrders = res.data.data;
        });

        ApiService.getFoods().then(function(res) {
          $scope.foodsList = res.data.data;
        });
      }

      $scope.setTab = function(tab) {
        $scope.activeTab = tab;
      };

      $scope.updateStatus = function(order, newStatus) {
        ApiService.updateOrderStatus(order.id, newStatus).then(function() {
          $rootScope.showToast('Order #' + order.orderNumber + ' marked as ' + newStatus, 'success');
          loadOrders();
        });
      };

      $scope.toggleAvailability = function(food) {
        var newStatus = !food.isAvailable;
        ApiService.updateAvailability(food.id, newStatus).then(function() {
          food.isAvailable = newStatus;
          $rootScope.showToast(food.name + ' availability updated', 'info');
        });
      };

      loadOrders();
    }])

    .controller('AdminDashboardController', ['$scope', '$location', '$rootScope', 'AuthService', 'ApiService', function($scope, $location, $rootScope, AuthService, ApiService) {
      if (!AuthService.isLoggedIn() || !AuthService.hasRole('ADMIN')) {
        $location.path('/admin/login');
        return;
      }

      $scope.user = AuthService.getCurrentUser();
      $scope.activeTab = 'overview'; // 'overview', 'foods', 'categories', 'orders', 'reports'
      $scope.stats = {};
      $scope.allFoods = [];
      $scope.allOrders = [];
      $scope.categories = [];

      $scope.showFoodModal = false;
      $scope.isEditingFood = false;
      $scope.foodForm = {
        name: '',
        description: '',
        price: 0,
        imageUrl: '',
        categoryId: 1,
        categoryName: 'Breakfast',
        foodType: 'VEG',
        isAvailable: true,
        preparationTimeMinutes: 15
      };

      $scope.newCategory = { name: '', description: '' };
      $scope.studentsList = [];
      $scope.staffList = [];
      $scope.newStaff = { fullName: '', email: '', password: '', phone: '', staffId: '', designation: '' };

      function loadDashboard() {
        ApiService.getDashboardStats().then(function(res) {
          $scope.stats = res.data.data;
        });

        ApiService.getFoods().then(function(res) {
          $scope.allFoods = res.data.data;
        });

        ApiService.getAllOrders().then(function(res) {
          $scope.allOrders = res.data.data;
        });

        ApiService.getCategories().then(function(res) {
          $scope.categories = res.data.data;
        });

        ApiService.getAllStudents().then(function(res) {
          $scope.studentsList = res.data.data;
        });

        ApiService.getAllStaff().then(function(res) {
          $scope.staffList = res.data.data;
        });
      }

      $scope.addNewStaff = function() {
        if ($scope.newStaff.fullName && $scope.newStaff.email) {
          ApiService.addStaff($scope.newStaff).then(function(res) {
            $scope.staffList.push(res.data.data);
            $rootScope.showToast('Staff member added successfully!', 'success');
            $scope.newStaff = { fullName: '', email: '', password: '', phone: '', staffId: '', designation: '' };
          });
        }
      };

      $scope.setTab = function(tab) {
        $scope.activeTab = tab;
      };

      $scope.openAddFoodModal = function() {
        $scope.isEditingFood = false;
        $scope.foodForm = {
          name: '',
          description: '',
          price: 60.00,
          imageUrl: 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=500&auto=format&fit=crop&q=60',
          categoryId: 1,
          categoryName: 'Breakfast',
          foodType: 'VEG',
          isAvailable: true,
          preparationTimeMinutes: 15
        };
        $scope.showFoodModal = true;
      };

      $scope.openEditFoodModal = function(food) {
        $scope.isEditingFood = true;
        $scope.foodForm = angular.copy(food);
        $scope.showFoodModal = true;
      };

      $scope.closeFoodModal = function() {
        $scope.showFoodModal = false;
      };

      $scope.saveFood = function() {
        // Look up category name if needed
        var cat = $scope.categories.find(function(c) { return c.id == $scope.foodForm.categoryId; });
        if (cat) $scope.foodForm.categoryName = cat.name;

        if ($scope.isEditingFood) {
          ApiService.updateFood($scope.foodForm.id, $scope.foodForm).then(function() {
            $rootScope.showToast('Food item updated!', 'success');
            $scope.closeFoodModal();
            loadDashboard();
          });
        } else {
          ApiService.addFood($scope.foodForm).then(function() {
            $rootScope.showToast('Food item created successfully!', 'success');
            $scope.closeFoodModal();
            loadDashboard();
          });
        }
      };

      $scope.deleteFood = function(foodId) {
        if (confirm('Are you sure you want to delete this food item?')) {
          ApiService.deleteFood(foodId).then(function() {
            $rootScope.showToast('Food item deleted', 'info');
            loadDashboard();
          });
        }
      };

      $scope.addCategory = function() {
        if ($scope.newCategory.name) {
          $scope.categories.push({
            id: Date.now(),
            name: $scope.newCategory.name,
            description: $scope.newCategory.description
          });
          $rootScope.showToast('Category added', 'success');
          $scope.newCategory = { name: '', description: '' };
        }
      };

      loadDashboard();
    }]);

})();
