import MusesList from './muses-list.vue'

MusesList.install = app => {
  app.component('MusesList', MusesList)
}

export default MusesList
