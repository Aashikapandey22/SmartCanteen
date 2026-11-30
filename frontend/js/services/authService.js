(function() {
  'use strict';

  angular.module('smartCanteenApp')
    .factory('AuthService', ['$q', '$http', 'API_CONFIG', function($q, $http, API_CONFIG) {
      var currentUser = null;

      // Restore session from localStorage if exists
      var storedUser = localStorage.getItem('smartcanteen_user');
      if (storedUser) {
        try {
          currentUser = JSON.parse(storedUser);
          if (currentUser && currentUser.token) {
            $http.defaults.headers.common['Authorization'] = 'Bearer ' + currentUser.token;
          }
        } catch(e) {
          currentUser = null;
        }
      }

      function setCurrentUser(user) {
        currentUser = user;
        if (user) {
          localStorage.setItem('smartcanteen_user', JSON.stringify(user));
          if (user.token) {
            $http.defaults.headers.common['Authorization'] = 'Bearer ' + user.token;
          }
        } else {
          localStorage.removeItem('smartcanteen_user');
          delete $http.defaults.headers.common['Authorization'];
        }
      }

      return {
        getCurrentUser: function() {
          return currentUser;
        },

        isLoggedIn: function() {
          return !!currentUser;
        },

        hasRole: function(role) {
          return currentUser && currentUser.role === role;
        },

        login: function(credentials, role) {
          if (!API_CONFIG.USE_MOCK) {
            var endpoint = '/auth/' + role.toLowerCase() + '/login';
            return $http.post(API_CONFIG.BASE_URL + endpoint, credentials)
              .then(function(res) {
                setCurrentUser(res.data.data);
                return res.data.data;
              });
          }

          var deferred = $q.defer();
          // Mock login acceptance
          var mockUser = {
            id: role === 'STUDENT' ? 1 : (role === 'STAFF' ? 2 : 3),
            email: credentials.email,
            fullName: role === 'STUDENT' ? 'Aashika Pandey' : (role === 'STAFF' ? 'Ramesh Kumar (Staff)' : 'Canteen Administrator'),
            role: role,
            rollNumber: role === 'STUDENT' ? 'STU-2024-889' : null,
            department: 'Computer Science',
            semester: '6th Semester',
            phone: '9876543210',
            token: 'mock-jwt-token-xyz'
          };
          setCurrentUser(mockUser);
          deferred.resolve(mockUser);
          return deferred.promise;
        },

        registerStudent: function(studentData) {
          if (!API_CONFIG.USE_MOCK) {
            return $http.post(API_CONFIG.BASE_URL + '/auth/student/register', studentData)
              .then(function(res) {
                setCurrentUser(res.data.data);
                return res.data.data;
              });
          }

          var deferred = $q.defer();
          var newUser = {
            id: Date.now(),
            email: studentData.email,
            fullName: studentData.fullName,
            role: 'STUDENT',
            rollNumber: studentData.rollNumber || 'STU-' + Math.floor(1000 + Math.random() * 9000),
            department: studentData.department || 'General',
            semester: studentData.semester || '1st Sem',
            phone: studentData.phone || '',
            token: 'mock-jwt-token-register'
          };
          setCurrentUser(newUser);
          deferred.resolve(newUser);
          return deferred.promise;
        },

        updateProfile: function(profileData) {
          if (!API_CONFIG.USE_MOCK) {
            return $http.put(API_CONFIG.BASE_URL + '/students/profile', profileData)
              .then(function(res) {
                if (res.data && res.data.success && res.data.data) {
                  var updated = res.data.data;
                  if (currentUser) {
                    currentUser.fullName = updated.fullName;
                    currentUser.phone = updated.phone;
                    currentUser.rollNumber = updated.rollNumber;
                    currentUser.department = updated.department;
                    currentUser.semester = updated.semester;
                    setCurrentUser(currentUser);
                  }
                  return currentUser;
                }
                return currentUser;
              });
          }

          if (currentUser) {
            angular.extend(currentUser, profileData);
            setCurrentUser(currentUser);
          }
          var deferred = $q.defer();
          deferred.resolve(currentUser);
          return deferred.promise;
        },

        logout: function() {
          setCurrentUser(null);
        }
      };
    }]);

})();
