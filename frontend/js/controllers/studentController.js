(function() {
  'use strict';

  angular.module('smartCanteenApp')
    .controller('AuthController', ['$scope', '$location', '$rootScope', 'AuthService', function($scope, $location, $rootScope, AuthService) {
      $scope.loginData = {
        email: '',
        password: ''
      };

      $scope.registerData = {
        fullName: '',
        email: '',
        password: '',
        phone: '',
        rollNumber: '',
        department: 'Computer Science',
        semester: '6th Sem'
      };

      $scope.loginStudent = function() {
        AuthService.login($scope.loginData, 'STUDENT').then(function(user) {
          $rootScope.showToast('Welcome back, ' + user.fullName + '!', 'success');
          $location.path('/student/dashboard');
        }, function(err) {
          $rootScope.showToast('Login failed: ' + (err.data ? err.data.message : 'Invalid credentials'), 'error');
        });
      };

      $scope.registerStudent = function() {
        AuthService.registerStudent($scope.registerData).then(function(user) {
          $rootScope.showToast('Account created successfully! Welcome, ' + user.fullName, 'success');
          $location.path('/student/dashboard');
        }, function(err) {
          $rootScope.showToast('Registration failed: ' + (err.data ? err.data.message : 'Please check details'), 'error');
        });
      };

      $scope.loginStaff = function() {
        AuthService.login($scope.loginData, 'STAFF').then(function(user) {
          $rootScope.showToast('Staff logged in successfully!', 'success');
          $location.path('/staff/dashboard');
        }, function(err) {
          $rootScope.showToast('Staff login failed', 'error');
        });
      };

      $scope.loginAdmin = function() {
        AuthService.login($scope.loginData, 'ADMIN').then(function(user) {
          $rootScope.showToast('Admin logged in successfully!', 'success');
          $location.path('/admin/dashboard');
        }, function(err) {
          $rootScope.showToast('Admin login failed', 'error');
        });
      };
    }])

    .controller('StudentDashboardController', ['$scope', '$location', 'AuthService', 'ApiService', 'CartService', function($scope, $location, AuthService, ApiService, CartService) {
      if (!AuthService.isLoggedIn() || !AuthService.hasRole('STUDENT')) {
        $location.path('/student/login');
        return;
      }

      $scope.user = AuthService.getCurrentUser();
      $scope.recentOrders = [];
      $scope.popularFoods = [];
      $scope.totalOrdersCount = 0;
      $scope.activeOrdersCount = 0;

      ApiService.getMyOrders().then(function(res) {
        $scope.recentOrders = res.data.data;
        $scope.totalOrdersCount = $scope.recentOrders.length;
        $scope.activeOrdersCount = $scope.recentOrders.filter(function(o) {
          return o.orderStatus !== 'COMPLETED' && o.orderStatus !== 'CANCELLED';
        }).length;
      });

      ApiService.getFoods().then(function(res) {
        $scope.popularFoods = res.data.data.slice(0, 4);
      });

      $scope.quickOrder = function(food) {
        CartService.addItem(food, 1);
        $location.path('/cart');
      };

      $scope.trackOrder = function(orderNumber) {
        $location.path('/order-tracking/' + orderNumber);
      };
    }])

    .controller('StudentProfileController', ['$scope', '$location', '$rootScope', 'AuthService', function($scope, $location, $rootScope, AuthService) {
      if (!AuthService.isLoggedIn() || !AuthService.hasRole('STUDENT')) {
        $location.path('/student/login');
        return;
      }

      $scope.profile = angular.copy(AuthService.getCurrentUser());

      $scope.saveProfile = function() {
        AuthService.updateProfile($scope.profile).then(function(updated) {
          $scope.profile = angular.copy(updated);
          $rootScope.showToast('Profile updated successfully!', 'success');
        }, function(err) {
          var msg = (err.data && err.data.message) ? err.data.message : 'Failed to update profile';
          $rootScope.showToast(msg, 'error');
        });
      };
    }])

    .controller('CartController', ['$scope', '$location', 'CartService', function($scope, $location, CartService) {
      $scope.cart = CartService;

      $scope.proceedToCheckout = function() {
        $location.path('/checkout');
      };

      $scope.continueShopping = function() {
        $location.path('/menu');
      };
    }])

    .controller('CheckoutController', ['$scope', '$location', '$rootScope', 'CartService', 'AuthService', 'ApiService', function($scope, $location, $rootScope, CartService, AuthService, ApiService) {
      if (CartService.getItems().length === 0) {
        $location.path('/cart');
        return;
      }

      $scope.cart = CartService;
      $scope.user = AuthService.getCurrentUser() || { fullName: 'Guest Student', email: 'student@canteen.com', phone: '9876543210' };

      $scope.orderForm = {
        pickupTime: '15-20 Mins (Earliest)',
        specialInstructions: ''
      };

      $scope.pickupTimeSlots = [
        '10-15 Mins (Immediate)',
        '15-20 Mins (Earliest)',
        '30 Mins Later',
        '12:30 PM (Lunch Slot A)',
        '01:15 PM (Lunch Slot B)',
        '03:30 PM (Snacks Break)'
      ];

      $scope.placeOrder = function() {
        var itemsPayload = CartService.getItems().map(function(item) {
          return {
            foodItemId: item.foodItem.id,
            foodName: item.foodItem.name,
            unitPrice: item.foodItem.price,
            quantity: item.quantity,
            subtotal: item.subtotal
          };
        });

        var orderPayload = {
          studentId: $scope.user.id || 1,
          studentName: $scope.user.fullName,
          studentEmail: $scope.user.email,
          totalAmount: CartService.getTotal(),
          pickupTime: $scope.orderForm.pickupTime,
          specialInstructions: $scope.orderForm.specialInstructions,
          items: itemsPayload
        };

        ApiService.placeOrder(orderPayload).then(function(res) {
          CartService.clearCart();
          $rootScope.showToast('Order placed successfully! Token generated.', 'success');
          $location.path('/order-tracking/' + res.data.data.orderNumber);
        });
      };
    }])

    .controller('MyOrdersController', ['$scope', '$location', 'AuthService', 'ApiService', function($scope, $location, AuthService, ApiService) {
      $scope.orders = [];

      ApiService.getMyOrders().then(function(res) {
        $scope.orders = res.data.data;
      });

      $scope.trackOrder = function(orderNumber) {
        $location.path('/order-tracking/' + orderNumber);
      };
    }])

    .controller('OrderTrackingController', ['$scope', '$routeParams', '$interval', 'ApiService', function($scope, $routeParams, $interval, ApiService) {
      $scope.orderNumber = $routeParams.orderNumber;
      $scope.order = null;
      $scope.steps = [
        { key: 'PENDING', label: 'Pending', icon: 'clock' },
        { key: 'CONFIRMED', label: 'Confirmed', icon: 'check-circle' },
        { key: 'PREPARING', label: 'Preparing', icon: 'fire' },
        { key: 'READY_FOR_PICKUP', label: 'Ready for Pickup', icon: 'box' },
        { key: 'COMPLETED', label: 'Completed', icon: 'award' }
      ];

      function loadOrderStatus() {
        if (!$scope.orderNumber) return;
        ApiService.getOrderByNumber($scope.orderNumber).then(function(res) {
          $scope.order = res.data.data;
          // If the order reached a terminal state (COMPLETED or CANCELLED), stop polling
          if ($scope.order && ($scope.order.orderStatus === 'COMPLETED' || $scope.order.orderStatus === 'CANCELLED')) {
            stopPolling();
          }
        }, function(err) {
          // If error occurs, do not crash UI
        });
      }

      loadOrderStatus();

      // Poll every 10 seconds for real-time status updates without duplicate timers
      var pollingTimer = $interval(function() {
        loadOrderStatus();
      }, 10000);

      function stopPolling() {
        if (angular.isDefined(pollingTimer)) {
          $interval.cancel(pollingTimer);
          pollingTimer = undefined;
        }
      }

      // Cleanup polling timer when controller scope is destroyed
      $scope.$on('$destroy', function() {
        stopPolling();
      });

      $scope.isStepCompleted = function(stepKey) {
        if (!$scope.order) return false;
        var orderStatuses = ['PENDING', 'CONFIRMED', 'PREPARING', 'READY_FOR_PICKUP', 'COMPLETED'];
        var currentIdx = orderStatuses.indexOf($scope.order.orderStatus);
        var targetIdx = orderStatuses.indexOf(stepKey);
        return currentIdx >= targetIdx;
      };

      $scope.isStepActive = function(stepKey) {
        return $scope.order && $scope.order.orderStatus === stepKey;
      };
    }]);

})();
