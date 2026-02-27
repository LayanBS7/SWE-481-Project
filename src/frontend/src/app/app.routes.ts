import { Routes } from '@angular/router';
import { HomeComponent } from './pages/home/home.component';   
import { BrowseMoviesComponent } from './pages/browseMovies/browseMovies.component';
import { SearchMoviesComponent } from './pages/searchMovies/searchMovies.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'home' },  //  default: home
  { path: 'home', component: HomeComponent },  


  //  home page
  { path: 'home', component: HomeComponent },

  //  browse / search page 
  { path: 'movies',
    component: BrowseMoviesComponent },
  { path: 'movies/genre/:genreId', component: BrowseMoviesComponent },
  { path: 'movies/star/:starId', component: BrowseMoviesComponent },
  { path: 'movies/genre/:genreId', component: BrowseMoviesComponent },
  { path: 'movies/star/:starId', component: BrowseMoviesComponent },
  { path: 'movies/search', component: SearchMoviesComponent }


];

